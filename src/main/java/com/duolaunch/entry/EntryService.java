package com.duolaunch.entry;

import com.duolaunch.account.Account;
import com.duolaunch.account.AccountRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EntryService {

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

	/** Wide enough for any record, for when she names no dates. */
	private static final LocalDate EARLIEST = LocalDate.of(1, 1, 1);

	private static final LocalDate LATEST = LocalDate.of(9999, 12, 31);

	/** "To", "from" or "'s" at the end of a name: "தேவிக்கு", "Devi's". */
	private static final Pattern NAME_ENDING = Pattern
		.compile("(?:-?(?:க்கு|கிட்ட|கிட்டே|யிடம்|யோட|kitta|k?ku)|['’]s)$");

	private final EntryParser parser;

	private final ProductRepository products;

	private final LedgerEntryRepository entries;

	private final AccountRepository accounts;

	EntryService(EntryParser parser, ProductRepository products, LedgerEntryRepository entries,
			AccountRepository accounts) {
		this.parser = parser;
		this.products = products;
		this.entries = entries;
		this.accounts = accounts;
	}

	public record Today(BigDecimal sales, BigDecimal spending) {
	}

	/** What a customer owes, and the sales it is for, oldest first. */
	public record Owed(String customer, BigDecimal amount, List<Unpaid> sales) {
	}

	/** A sale not yet paid for in full. Payments clear the oldest sales first. */
	public record Unpaid(Long id, Long productId, String item, BigDecimal quantity, String unit, LocalDate date,
			BigDecimal owed) {

		static Unpaid of(LedgerEntry sale) {
			return new Unpaid(sale.getId(), sale.getProductId(), sale.getItemName(), sale.getQuantity(), sale.getUnit(),
					sale.getEntryDate(), sale.getOwed());
		}

		Unpaid with(BigDecimal amount) {
			return new Unpaid(id, productId, item, quantity, unit, date, amount);
		}

		/** After some of it came back. If all of it did and money is still owed, it keeps its count. */
		Unpaid less(BigDecimal returned) {
			BigDecimal left = quantity.subtract(returned);
			return left.signum() > 0 ? new Unpaid(id, productId, item, left, unit, date, owed) : this;
		}

	}

	/**
	 * What a customer bought in a day, and what of it came back since. The total is without what came back. Due is
	 * what is left after every payment so far, and paid is the rest.
	 */
	public record Bill(Long number, LocalDate date, String customer, List<BillLine> lines, List<BillLine> returned,
			BigDecimal total,
			BigDecimal paid, BigDecimal due) {
	}

	/** A payment, the sales it went towards, and what the customer owed straight after it. */
	public record Receipt(Long number, LocalDate date, String customer, List<Unpaid> lines, BigDecimal total,
			BigDecimal due) {
	}

	public record BillLine(Long productId, String item, BigDecimal quantity, String unit, BigDecimal amount) {
	}

	/**
	 * A week of her business. Profit is what she sold for less what those things cost her to make; spending is
	 * everything she paid out. Collected is money customers paid back for earlier sales. Sales and profit are after
	 * taking off returned, the worth of what came back.
	 */
	public record Week(LocalDate from, LocalDate to, BigDecimal sales, BigDecimal spending, BigDecimal profit,
			BigDecimal collected, BigDecimal toCollect, BigDecimal returned, BigDecimal salesBefore, List<Day> days, List<Seller> best,
			WeekInWords words) {
	}

	public record Day(LocalDate date, BigDecimal sales, BigDecimal spending) {
	}

	/**
	 * Her business month by month, for a bank or loan scheme. The average leaves out the month still going on,
	 * unless it is the only one. Stock is valued at what each thing costs her to make. A year of sales is twelve
	 * average months, and empty until she has a full month of records.
	 */
	public record Summary(LocalDate from, LocalDate to, LocalDate firstRecord, List<Month> months, Month total,
			Month average, int monthsAveraged, BigDecimal stockValue, BigDecimal stockCount, BigDecimal toCollect,
			List<Seller> best, BigDecimal yearSales) {
	}

	public record Month(String month, boolean sofar, BigDecimal sales, BigDecimal spending, BigDecimal profit) {

		/** Sales less everything spent. */
		public BigDecimal left() {
			return sales.subtract(spending);
		}

	}

	/** What went in and out over some days. Sales, profit and returned are as in {@link Week}. */
	public record Totals(BigDecimal sales, BigDecimal spending, BigDecimal profit, BigDecimal returned, List<Item> sold,
			List<Seller> bought) {
	}

	/** One thing she sold. The id is empty when the product has since been deleted. */
	public record Item(Long productId, String name, BigDecimal quantity, BigDecimal amount, BigDecimal profit) {
	}

	public record Seller(Long productId, String name, BigDecimal quantity, BigDecimal amount) {
	}

	public List<DraftEntry> understand(Long ownerId, String text) {
		List<DraftEntry> drafts = parser.parse(text, products.findByOwnerIdOrderByName(ownerId));
		if (drafts.stream().noneMatch(draft -> draft.type() == EntryType.RETURN
				|| draft.type() == EntryType.PAYMENT && draft.customer() != null)) {
			return drafts;
		}
		// She may say "Devi" for someone her records call "தேவி".
		Balances balances = balances(ownerId);
		return drafts.stream().map(draft -> {
			Balance known = draft.customer() == null ? null : balances.of(draft.customer());
			if (draft.type() == EntryType.RETURN) {
				return draft.returned(known == null ? draft.customer() : known.name,
						draft.amount() != null ? draft.amount() : worth(ownerId, draft, known));
			}
			return known == null || draft.type() != EntryType.PAYMENT ? draft : draft.from(known.name);
		}).toList();
	}

	/** What came back is worth what this customer last paid for one, or else her price. */
	private BigDecimal worth(Long ownerId, DraftEntry draft, Balance customer) {
		if (draft.productId() == null || draft.quantity() == null) {
			return null;
		}
		return Optional.ofNullable(customer)
			.flatMap(known -> known.lastPrice(draft.productId()))
			.or(() -> products.findByIdAndOwnerId(draft.productId(), ownerId).map(Product::getPrice))
			.map(price -> price.multiply(draft.quantity()).setScale(2, RoundingMode.HALF_UP))
			.orElse(null);
	}

	/** Saves every line or none of them. */
	@Transactional
	public List<LedgerEntry> confirm(Long ownerId, String originalText, List<EntryController.Line> lines) {
		return save(ownerId, originalText, lines, false);
	}

	/**
	 * Saves records from months ago without changing today's stock. Only for filling the demo account with history;
	 * owners can only record the last month.
	 */
	public List<LedgerEntry> addHistory(Long ownerId, String originalText, List<EntryController.Line> lines) {
		return save(ownerId, originalText, lines, true);
	}

	private List<LedgerEntry> save(Long ownerId, String originalText, List<EntryController.Line> lines,
			boolean history) {
		Account owner = accounts.getReferenceById(ownerId);
		LocalDate today = LocalDate.now(INDIA);
		Balances balances = balances(ownerId);
		List<LedgerEntry> saved = new ArrayList<>();
		for (EntryController.Line line : lines) {
			LocalDate date = line.entryDate() == null ? today : line.entryDate();
			require(!date.isAfter(today) && (history || !date.isBefore(today.minusDays(31))),
					"Choose a day in the last month");
			LedgerEntry entry = switch (line.type()) {
				case PURCHASE -> purchase(owner, line, date, originalText);
				case PAYMENT -> payment(owner, line, date, originalText, balances);
				case SALE, MADE -> stockEntry(owner, line, date, originalText, !history);
				case RETURN -> returned(owner, line, date, originalText, !history, balances);
			};
			if (history) {
				entry.leaveStockAlone();
			}
			saved.add(entries.save(entry));
			// A payment has already been taken off, when it was checked.
			if (entry.getCustomer() != null && entry.getType() != EntryType.PAYMENT) {
				balances.record(entry);
			}
		}
		return saved;
	}

	/** Takes the old line off her stock and puts the corrected one on. It keeps its place among her records. */
	@Transactional
	public LedgerEntry correct(Long ownerId, Long entryId, EntryController.Line line) {
		LedgerEntry entry = find(ownerId, entryId);
		require((line.type() == EntryType.PAYMENT) == (entry.getType() == EntryType.PAYMENT),
				"A payment can't become something else");
		require((line.type() == EntryType.RETURN) == (entry.getType() == EntryType.RETURN),
				"A return can't become something else");
		LocalDate today = LocalDate.now(INDIA);
		LocalDate date = line.entryDate() == null ? entry.getEntryDate() : line.entryDate();
		require(date.equals(entry.getEntryDate()) || !date.isAfter(today) && !date.isBefore(today.minusDays(31)),
				"Choose a day in the last month");
		Account owner = accounts.getReferenceById(ownerId);
		LedgerEntry corrected = switch (line.type()) {
			case PURCHASE -> purchase(owner, line, date, null);
			case PAYMENT -> payment(owner, line, date, null, balances(ownerId, entryId));
			case SALE, MADE -> stockEntry(owner, line, date, null, entry.isCountedInStock());
			case RETURN -> returned(owner, line, date, null, entry.isCountedInStock(), balances(ownerId, entryId));
		};
		entry.undoStock();
		entry.correct(corrected);
		requirePaymentsStillFit(ownerId);
		return entry;
	}

	@Transactional
	public void delete(Long ownerId, Long entryId) {
		LedgerEntry entry = find(ownerId, entryId);
		entry.undoStock();
		entries.delete(entry);
		requirePaymentsStillFit(ownerId);
	}

	private LedgerEntry find(Long ownerId, Long entryId) {
		return entries.findByIdAndOwnerId(entryId, ownerId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	/** Refuses a change that would leave a customer having paid, or been let off, more than they owed at the time. */
	private void requirePaymentsStillFit(Long ownerId) {
		Balances balances = new Balances();
		for (LedgerEntry entry : entries.findByOwnerIdAndCustomerIsNotNullOrderById(ownerId)) {
			balances.record(entry);
			if (balances.of(entry.getCustomer()).amount.signum() < 0) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						entry.getCustomer() + " has already paid towards this or returned it. Correct that first");
			}
		}
	}

	/** Her latest records that match, each payment with the sales it went towards. */
	public List<LedgerEntry> recent(Long ownerId, EntryController.Filter filter, int limit) {
		boolean anyone = filter.customer() == null || filter.customer().isBlank();
		// Only Java knows which names are the same customer, so the limit has to wait until after that.
		List<LedgerEntry> recent = entries.search(ownerId, filter.type(), filter.productId(),
				filter.from() == null ? EARLIEST : filter.from(), filter.to() == null ? LATEST : filter.to(),
				anyone ? Limit.of(limit) : Limit.unlimited());
		if (!anyone) {
			CustomerNames names = new CustomerNames();
			Map<Long, String> keys = new HashMap<>();
			entries.findByOwnerIdAndCustomerIsNotNullOrderById(ownerId)
				.forEach(entry -> keys.put(entry.getId(), names.key(entry.getCustomer())));
			String wanted = names.key(filter.customer());
			recent = recent.stream().filter(entry -> wanted.equals(keys.get(entry.getId()))).limit(limit).toList();
		}
		if (recent.stream().anyMatch(entry -> entry.getType() == EntryType.PAYMENT)) {
			Map<Long, List<Unpaid>> cleared = new LinkedHashMap<>();
			Balances balances = new Balances();
			for (LedgerEntry entry : entries.findByOwnerIdAndCustomerIsNotNullOrderById(ownerId)) {
				cleared.put(entry.getId(), balances.record(entry));
			}
			recent.stream()
				.filter(entry -> entry.getType() == EntryType.PAYMENT)
				.forEach(entry -> entry.setPaidFor(cleared.get(entry.getId())));
		}
		return recent;
	}

	/** Each customer once, by the latest spelling she used, in order of name. */
	public List<String> customers(Long ownerId) {
		return balances(ownerId).byCustomer.values()
			.stream()
			.map(balance -> balance.name)
			.sorted(String.CASE_INSENSITIVE_ORDER)
			.toList();
	}

	public List<Owed> owed(Long ownerId) {
		return balances(ownerId).byCustomer.values()
			.stream()
			.filter(balance -> balance.amount.signum() > 0)
			.sorted(Comparator.comparing((Balance balance) -> balance.amount).reversed())
			.map(balance -> new Owed(balance.name, balance.amount, List.copyOf(balance.open)))
			.toList();
	}

	/** Sales to the same named customer on the same day share a bill, numbered after the first of them. */
	public Bill bill(Long ownerId, Long entryId) {
		LedgerEntry chosen = entries.findByIdAndOwnerId(entryId, ownerId)
			.filter(entry -> entry.getType() == EntryType.SALE)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		String customer = chosen.getCustomer();
		Balances balances = balances(ownerId);
		List<LedgerEntry> sales = customer == null ? List.of(chosen)
				: entries.findByOwnerIdAndEntryDateBetween(ownerId, chosen.getEntryDate(), chosen.getEntryDate())
					.stream()
					.filter(entry -> entry.getType() == EntryType.SALE && entry.getCustomer() != null
							&& balances.of(entry.getCustomer()) == balances.of(customer))
					.sorted(Comparator.comparing(LedgerEntry::getId))
					.toList();
		BigDecimal due;
		if (customer == null) {
			due = chosen.getOwed() == null ? BigDecimal.ZERO : chosen.getOwed();
		}
		else {
			List<Long> ids = sales.stream().map(LedgerEntry::getId).toList();
			due = balances.of(customer).open.stream()
				.filter(unpaid -> ids.contains(unpaid.id()))
				.map(Unpaid::owed)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		}
		List<BillLine> returned = customer == null ? List.of()
				: sales.stream().flatMap(sale -> balances.of(customer).returned(sale.getId())).toList();
		BigDecimal total = sales.stream()
			.map(LedgerEntry::getAmount)
			.reduce(BigDecimal.ZERO, BigDecimal::add)
			.subtract(returned.stream().map(BillLine::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
		return new Bill(sales.getFirst().getId(), chosen.getEntryDate(), customer,
				sales.stream()
					.map(sale -> new BillLine(sale.getProductId(), sale.getItemName(), sale.getQuantity(), sale.getUnit(), sale.getAmount()))
					.toList(),
				returned, total, total.subtract(due), due);
	}

	/** Goes through the customer's sales and payments again, up to this payment, to see what it paid for. */
	public Receipt receipt(Long ownerId, Long entryId) {
		LedgerEntry payment = entries.findByIdAndOwnerId(entryId, ownerId)
			.filter(entry -> entry.getType() == EntryType.PAYMENT)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		Balances balances = new Balances();
		List<Unpaid> cleared = List.of();
		for (LedgerEntry entry : entries.findByOwnerIdAndCustomerIsNotNullOrderById(ownerId)) {
			if (entry.getId() <= entryId) {
				// The last one is the payment itself.
				cleared = balances.record(entry);
			}
		}
		return new Receipt(payment.getId(), payment.getEntryDate(), payment.getCustomer(), cleared, payment.getAmount(),
				balances.of(payment.getCustomer()).amount);
	}

	/** What each customer owes: what they didn't pay for sales, less what they paid or returned since. */
	private Balances balances(Long ownerId) {
		return balances(ownerId, null);
	}

	/** The same, as if one record had never been made. */
	private Balances balances(Long ownerId, Long without) {
		Balances balances = new Balances();
		for (LedgerEntry entry : entries.findByOwnerIdAndCustomerIsNotNullOrderById(ownerId)) {
			if (!entry.getId().equals(without)) {
				balances.record(entry);
			}
		}
		return balances;
	}

	/** Every customer's balance, however their name was written. Records go in oldest first. */
	private static final class Balances {

		private final CustomerNames names = new CustomerNames();

		private final Map<String, Balance> byCustomer = new LinkedHashMap<>();

		/** Empty when no such customer is in her records. */
		Balance of(String customer) {
			return byCustomer.get(names.key(customer));
		}

		/** Adds a sale, or takes off a payment or a return, and gives back what a payment cleared. */
		List<Unpaid> record(LedgerEntry entry) {
			Balance balance = byCustomer.computeIfAbsent(names.key(entry.getCustomer()),
					name -> new Balance(entry.getCustomer()));
			balance.name = entry.getCustomer();
			return balance.record(entry);
		}

	}

	private static final class Balance {

		/** The latest spelling she used. */
		private String name;

		private BigDecimal amount = BigDecimal.ZERO;

		private final List<Unpaid> open = new ArrayList<>();

		/** Everything they bought, oldest first. */
		private final List<Kept> bought = new ArrayList<>();

		Balance(String name) {
			this.name = name;
		}

		void owe(Unpaid sale) {
			amount = amount.add(sale.owed());
			open.add(sale);
		}

		/** Adds a sale, or takes off a payment or a return, and gives back what a payment cleared. */
		List<Unpaid> record(LedgerEntry entry) {
			if (entry.getType() == EntryType.SALE) {
				bought.add(new Kept(entry));
				if (entry.getOwed() != null) {
					owe(Unpaid.of(entry));
				}
			}
			if (entry.getType() == EntryType.RETURN) {
				takeBack(entry);
			}
			return entry.getType() == EntryType.PAYMENT ? pay(entry.getAmount()) : List.of();
		}

		/** What they paid for one of these the last time, unless she gave it away. */
		Optional<BigDecimal> lastPrice(Long productId) {
			return bought.reversed()
				.stream()
				.map(kept -> kept.sale)
				.filter(sale -> productId.equals(sale.getProductId()) && sale.getAmount().signum() > 0)
				.findFirst()
				.map(sale -> sale.getAmount().divide(sale.getQuantity(), 2, RoundingMode.HALF_UP));
		}

		/** What came back of one sale, for its bill. */
		Stream<BillLine> returned(Long saleId) {
			return bought.stream().filter(kept -> kept.sale.getId().equals(saleId)).flatMap(kept -> kept.returned.stream());
		}

		/**
		 * Counts a return against the latest sales of the same thing. What it takes off their debt comes off those
		 * sales first, then off the oldest, as a payment does.
		 */
		private void takeBack(LedgerEntry entry) {
			BigDecimal count = entry.getQuantity();
			BigDecimal worth = entry.getAmount();
			BigDecimal debt = entry.getTakenOff();
			for (Kept kept : bought.reversed()) {
				if (count.signum() == 0) {
					break;
				}
				if (entry.getProductId() == null || !entry.getProductId().equals(kept.sale.getProductId())
						|| kept.quantity.signum() == 0) {
					continue;
				}
				BigDecimal some = count.min(kept.quantity);
				BigDecimal value = (some.compareTo(count) == 0 ? worth
						: worth.multiply(some).divide(count, 2, RoundingMode.HALF_UP)).min(kept.amount);
				kept.quantity = kept.quantity.subtract(some);
				kept.amount = kept.amount.subtract(value);
				kept.returned.add(new BillLine(entry.getProductId(), entry.getItemName(), some, entry.getUnit(), value));
				count = count.subtract(some);
				worth = worth.subtract(value);
				debt = debt.subtract(clear(kept.sale.getId(), some, value.min(debt)));
			}
			pay(debt);
		}

		/** Takes up to this much off what is owed for one sale, and says how much that was. */
		private BigDecimal clear(Long saleId, BigDecimal count, BigDecimal most) {
			for (int i = 0; i < open.size(); i++) {
				Unpaid sale = open.get(i);
				if (sale.id().equals(saleId)) {
					BigDecimal off = most.min(sale.owed());
					amount = amount.subtract(off);
					if (off.compareTo(sale.owed()) == 0) {
						open.remove(i);
					}
					else {
						open.set(i, sale.with(sale.owed().subtract(off)).less(count));
					}
					return off;
				}
			}
			return BigDecimal.ZERO;
		}

		/** Clears the oldest unpaid sales first, and returns how much of each this paid. */
		List<Unpaid> pay(BigDecimal paid) {
			amount = amount.subtract(paid);
			List<Unpaid> cleared = new ArrayList<>();
			while (paid.signum() > 0 && !open.isEmpty()) {
				Unpaid oldest = open.getFirst();
				if (oldest.owed().compareTo(paid) <= 0) {
					paid = paid.subtract(oldest.owed());
					cleared.add(open.removeFirst());
				}
				else {
					cleared.add(oldest.with(paid));
					open.set(0, oldest.with(oldest.owed().subtract(paid)));
					paid = BigDecimal.ZERO;
				}
			}
			return cleared;
		}

	}

	/** How much of a sale the customer still has, and what came back. */
	private static final class Kept {

		private final LedgerEntry sale;

		private BigDecimal quantity;

		private BigDecimal amount;

		private final List<BillLine> returned = new ArrayList<>();

		Kept(LedgerEntry sale) {
			this.sale = sale;
			this.quantity = sale.getQuantity();
			this.amount = sale.getAmount();
		}

	}

	private static LedgerEntry payment(Account owner, EntryController.Line line, LocalDate date, String originalText,
			Balances balances) {
		require(line.customer() != null && !line.customer().isBlank(), "Say who paid");
		require(line.amount() != null && line.amount().signum() > 0, "Enter the amount paid");
		String customer = line.customer().strip();
		Balance balance = balances.of(customer);
		require(balance != null && balance.amount.signum() > 0, customer + " doesn't owe you anything");
		require(line.amount().compareTo(balance.amount) <= 0, customer + " only owes ₹" + balance.amount.toPlainString());
		balance.pay(line.amount());
		return new LedgerEntry(owner, EntryType.PAYMENT, null, balance.name, null, null, line.amount(), balance.name, null,
				date, originalText);
	}

	public Week week(Long ownerId) {
		LocalDate to = LocalDate.now(INDIA);
		LocalDate from = to.minusDays(6);
		List<LedgerEntry> fortnight = entries.findByOwnerIdAndEntryDateBetween(ownerId, from.minusDays(7), to);
		BigDecimal salesBefore = fortnight.stream()
			.filter(entry -> entry.getEntryDate().isBefore(from))
			.map(LedgerEntry::sales)
			.reduce(BigDecimal.ZERO, BigDecimal::add);
		List<LedgerEntry> week = fortnight.stream().filter(entry -> !entry.getEntryDate().isBefore(from)).toList();

		BigDecimal profit = BigDecimal.ZERO;
		BigDecimal collected = BigDecimal.ZERO;
		BigDecimal returned = BigDecimal.ZERO;
		Map<LocalDate, BigDecimal[]> byDay = new LinkedHashMap<>();
		for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
			byDay.put(date, new BigDecimal[] { BigDecimal.ZERO, BigDecimal.ZERO });
		}
		Map<Object, Seller> sellers = new LinkedHashMap<>();
		for (LedgerEntry entry : week) {
			BigDecimal[] day = byDay.get(entry.getEntryDate());
			switch (entry.getType()) {
				case SALE, RETURN -> {
					day[0] = day[0].add(entry.sales());
					profit = profit.add(entry.profit());
					returned = entry.getType() == EntryType.RETURN ? returned.add(entry.getAmount()) : returned;
					addSeller(sellers, entry);
				}
				case PURCHASE -> day[1] = day[1].add(entry.getAmount());
				case PAYMENT -> collected = collected.add(entry.getAmount());
				case MADE -> {
				}
			}
		}
		List<Day> days = byDay.entrySet()
			.stream()
			.map(day -> new Day(day.getKey(), day.getValue()[0], day.getValue()[1]))
			.toList();
		BigDecimal sales = days.stream().map(Day::sales).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal spending = days.stream().map(Day::spending).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal toCollect = owed(ownerId).stream().map(Owed::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
		List<Seller> best = best(sellers, ownerId);
		WeekInWords words = WeekInWords.of(sales, returned, salesBefore, spending, profit, collected, toCollect, best,
				products.findByOwnerIdOrderByName(ownerId));
		return new Week(from, to, sales, spending, profit, collected, toCollect, returned, salesBefore, days, best,
				words);
	}

	/** Adds a sale to what each thing brought in, or takes a return off it. */
	private static void addSeller(Map<Object, Seller> sellers, LedgerEntry entry) {
		sellers.merge(entry.getProductId() == null ? entry.getItemName() : entry.getProductId(),
				new Seller(entry.getProductId(), entry.getItemName(), entry.sold(), entry.sales()),
				(a, b) -> new Seller(a.productId(), a.name(), a.quantity().add(b.quantity()), a.amount().add(b.amount())));
	}

	/** The three that brought in the most, leaving out what all came back. */
	private List<Seller> best(Map<Object, Seller> sellers, Long ownerId) {
		Map<Long, String> names = namesNow(ownerId);
		return sellers.values()
			.stream()
			.filter(seller -> seller.quantity().signum() > 0)
			.sorted(Comparator.comparing(Seller::amount).reversed())
			.limit(3)
			.map(seller -> new Seller(seller.productId(), names.getOrDefault(seller.productId(), seller.name()),
					seller.quantity(), seller.amount()))
			.toList();
	}

	/** She may have renamed a product since she sold it. */
	private Map<Long, String> namesNow(Long ownerId) {
		return products.findByOwnerIdOrderByName(ownerId)
			.stream()
			.collect(java.util.stream.Collectors.toMap(Product::getId, Product::getName));
	}

	/** Between two days, both included. The biggest amounts come first. */
	public Totals totals(Long ownerId, LocalDate from, LocalDate to) {
		BigDecimal returned = BigDecimal.ZERO;
		Map<Object, Item> sold = new LinkedHashMap<>();
		Map<String, Seller> bought = new LinkedHashMap<>();
		for (LedgerEntry entry : entries.findByOwnerIdAndEntryDateBetween(ownerId, from, to)) {
			if (entry.getType() == EntryType.SALE || entry.getType() == EntryType.RETURN) {
				returned = entry.getType() == EntryType.RETURN ? returned.add(entry.getAmount()) : returned;
				sold.merge(entry.getProductId() == null ? entry.getItemName() : entry.getProductId(),
						new Item(entry.getProductId(), entry.getItemName(), entry.sold(), entry.sales(), entry.profit()),
						(a, b) -> new Item(a.productId(), b.name(), a.quantity().add(b.quantity()),
								a.amount().add(b.amount()), a.profit().add(b.profit())));
			}
			else if (entry.getType() == EntryType.PURCHASE) {
				bought.merge(entry.getItemName().toLowerCase(),
						new Seller(null, entry.getItemName(), BigDecimal.ONE, entry.getAmount()),
						(a, b) -> new Seller(a.productId(), a.name(), a.quantity().add(b.quantity()), a.amount().add(b.amount())));
			}
		}
		Map<Long, String> names = namesNow(ownerId);
		List<Item> items = sold.values().stream()
			.map(item -> new Item(item.productId(), names.getOrDefault(item.productId(), item.name()), item.quantity(),
					item.amount(), item.profit()))
			.sorted(Comparator.comparing(Item::amount).reversed()).toList();
		List<Seller> spent = bought.values().stream().sorted(Comparator.comparing(Seller::amount).reversed()).toList();
		return new Totals(items.stream().map(Item::amount).reduce(BigDecimal.ZERO, BigDecimal::add),
				spent.stream().map(Seller::amount).reduce(BigDecimal.ZERO, BigDecimal::add),
				items.stream().map(Item::profit).reduce(BigDecimal.ZERO, BigDecimal::add), returned,
				items.stream().filter(item -> item.quantity().signum() > 0).toList(), spent);
	}

	/** The customer named anywhere in what she said, and what they owe, which may be nothing. */
	public Optional<Owed> customerIn(Long ownerId, String said) {
		Balances balances = balances(ownerId);
		String[] words = said.strip().split("[\\s,?!.]+");
		for (int length = Math.min(3, words.length); length > 0; length--) {
			for (int start = 0; start + length <= words.length; start++) {
				String name = String.join(" ", List.of(words).subList(start, start + length));
				for (String spelling : List.of(name, NAME_ENDING.matcher(name).replaceFirst(""))) {
					Balance balance = spelling.isBlank() ? null : balances.of(spelling);
					if (balance != null) {
						return Optional.of(new Owed(balance.name, balance.amount.max(BigDecimal.ZERO), List.copyOf(balance.open)));
					}
				}
			}
		}
		return Optional.empty();
	}

	public Summary summary(Long ownerId, int count) {
		LocalDate to = LocalDate.now(INDIA);
		YearMonth current = YearMonth.from(to);
		YearMonth first = current.minusMonths(count - 1);
		Map<YearMonth, BigDecimal[]> byMonth = new LinkedHashMap<>();
		for (YearMonth month = first; !month.isAfter(current); month = month.plusMonths(1)) {
			byMonth.put(month, new BigDecimal[] { BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO });
		}
		Map<Object, Seller> sellers = new LinkedHashMap<>();
		for (LedgerEntry entry : entries.findByOwnerIdAndEntryDateBetween(ownerId, first.atDay(1), to)) {
			BigDecimal[] month = byMonth.get(YearMonth.from(entry.getEntryDate()));
			if (entry.getType() == EntryType.SALE || entry.getType() == EntryType.RETURN) {
				month[0] = month[0].add(entry.sales());
				month[2] = month[2].add(entry.profit());
				addSeller(sellers, entry);
			}
			else if (entry.getType() == EntryType.PURCHASE) {
				month[1] = month[1].add(entry.getAmount());
			}
		}
		List<Month> months = byMonth.entrySet()
			.stream()
			.map(month -> new Month(month.getKey().toString(), month.getKey().equals(current), month.getValue()[0],
					month.getValue()[1], month.getValue()[2]))
			.toList();
		Month total = add(months, "total");
		// Leave out months before her first record, and the month still going on unless it is the only one.
		LocalDate firstRecord = entries.findFirstByOwnerIdOrderByEntryDateAsc(ownerId)
			.map(LedgerEntry::getEntryDate)
			.orElse(null);
		List<Month> full = months.stream()
			.filter(month -> !month.sofar())
			.filter(month -> firstRecord != null && !YearMonth.parse(month.month()).isBefore(YearMonth.from(firstRecord)))
			.toList();
		List<Month> averaged = full.isEmpty() ? List.of(months.getLast()) : full;
		Month sum = add(averaged, "average");
		BigDecimal n = BigDecimal.valueOf(averaged.size());
		Month average = new Month("average", false, sum.sales().divide(n, 0, RoundingMode.HALF_UP),
				sum.spending().divide(n, 0, RoundingMode.HALF_UP), sum.profit().divide(n, 0, RoundingMode.HALF_UP));

		BigDecimal stockValue = BigDecimal.ZERO;
		BigDecimal stockCount = BigDecimal.ZERO;
		for (Product product : products.findByOwnerIdOrderByName(ownerId)) {
			if (product.getStock().signum() > 0) {
				stockValue = stockValue.add(product.getStock().multiply(product.getCost()));
				stockCount = stockCount.add(product.getStock());
			}
		}
		BigDecimal toCollect = owed(ownerId).stream().map(Owed::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
		List<Seller> best = best(sellers, ownerId);
		return new Summary(first.atDay(1), to, firstRecord, months, total, average, averaged.size(), stockValue,
				stockCount, toCollect, best, full.isEmpty() ? null : average.sales().multiply(BigDecimal.valueOf(12)));
	}

	private static Month add(List<Month> months, String name) {
		return new Month(name, false, months.stream().map(Month::sales).reduce(BigDecimal.ZERO, BigDecimal::add),
				months.stream().map(Month::spending).reduce(BigDecimal.ZERO, BigDecimal::add),
				months.stream().map(Month::profit).reduce(BigDecimal.ZERO, BigDecimal::add));
	}

	public Today today(Long ownerId) {
		LocalDate today = LocalDate.now(INDIA);
		return new Today(
				entries.totalAmount(ownerId, EntryType.SALE, today)
					.subtract(entries.totalAmount(ownerId, EntryType.RETURN, today)),
				entries.totalAmount(ownerId, EntryType.PURCHASE, today));
	}

	/** What it is worth comes off what the customer owes first. She gives back the rest in money. */
	private LedgerEntry returned(Account owner, EntryController.Line line, LocalDate date, String originalText,
			boolean changeStock, Balances balances) {
		require(line.productId() != null, "Choose a product");
		require(line.quantity() != null, "Enter how many");
		require(line.amount() != null, "Enter what it was worth");
		Product product = products.findByIdAndOwnerId(line.productId(), owner.getId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found"));
		boolean restocked = !Boolean.FALSE.equals(line.restocked());
		if (changeStock && restocked) {
			product.changeStock(line.quantity());
		}
		String customer = line.customer() == null || line.customer().isBlank() ? null : line.customer().strip();
		Balance balance = customer == null ? null : balances.of(customer);
		BigDecimal takenOff = balance == null ? BigDecimal.ZERO : line.amount().min(balance.amount.max(BigDecimal.ZERO));
		return LedgerEntry.returned(owner, product, line.quantity(), line.unit(), line.amount(),
				balance == null ? customer : balance.name, takenOff, restocked, date, originalText);
	}

	private static LedgerEntry purchase(Account owner, EntryController.Line line, LocalDate date,
			String originalText) {
		require(line.itemName() != null && !line.itemName().isBlank(), "Say what was bought");
		require(line.amount() != null, "Enter the amount paid");
		return new LedgerEntry(owner, EntryType.PURCHASE, null, line.itemName().strip(), line.quantity(),
				line.unit(), line.amount(), null, null, date, originalText);
	}

	private LedgerEntry stockEntry(Account owner, EntryController.Line line, LocalDate date, String originalText,
			boolean changeStock) {
		boolean sale = line.type() == EntryType.SALE;
		require(line.productId() != null, "Choose a product");
		require(line.quantity() != null, "Enter how many");
		require(!sale || line.amount() != null, "Enter the sale amount");
		require(!sale || line.owed() == null || line.owed().compareTo(line.amount()) <= 0,
				"The amount still owed can't be more than the sale");
		require(!sale || line.owed() == null || line.owed().signum() == 0
				|| line.customer() != null && !line.customer().isBlank(), "Say who still has to pay");
		Product product = products.findByIdAndOwnerId(line.productId(), owner.getId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found"));
		if (changeStock) {
			product.changeStock(sale ? line.quantity().negate() : line.quantity());
		}
		String customer = sale && line.customer() != null && !line.customer().isBlank() ? line.customer().strip() : null;
		BigDecimal owed = sale && line.owed() != null && line.owed().signum() > 0 ? line.owed() : null;
		return new LedgerEntry(owner, line.type(), product, product.getName(), line.quantity(), line.unit(),
				sale ? line.amount() : null, customer, owed, date, originalText);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}
	}

}
