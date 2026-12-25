package com.duolaunch.entry;

import com.duolaunch.account.Account;
import com.duolaunch.account.AccountRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EntryService {

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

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

	public record Owed(String customer, BigDecimal amount) {
	}

	public List<DraftEntry> understand(Long ownerId, String text) {
		return parser.parse(text, products.findByOwnerIdOrderByName(ownerId));
	}

	/** Saves every line or none of them. */
	@Transactional
	public List<LedgerEntry> confirm(Long ownerId, String originalText, List<EntryController.Line> lines) {
		Account owner = accounts.getReferenceById(ownerId);
		LocalDate today = LocalDate.now(INDIA);
		Map<String, Balance> balances = balances(ownerId);
		List<LedgerEntry> saved = new ArrayList<>();
		for (EntryController.Line line : lines) {
			LocalDate date = line.entryDate() == null ? today : line.entryDate();
			require(!date.isAfter(today) && !date.isBefore(today.minusDays(31)), "Choose a day in the last month");
			LedgerEntry entry = switch (line.type()) {
				case PURCHASE -> purchase(owner, line, date, originalText);
				case PAYMENT -> payment(owner, line, date, originalText, balances);
				case SALE, MADE -> stockEntry(owner, line, date, originalText);
			};
			if (entry.getOwed() != null && entry.getCustomer() != null) {
				balances.computeIfAbsent(key(entry.getCustomer()), name -> new Balance(entry.getCustomer()))
					.add(entry.getOwed());
			}
			saved.add(entries.save(entry));
		}
		return saved;
	}

	public List<LedgerEntry> recent(Long ownerId) {
		return entries.findTop20ByOwnerIdOrderByIdDesc(ownerId);
	}

	public List<Owed> owed(Long ownerId) {
		return balances(ownerId).values()
			.stream()
			.filter(balance -> balance.amount.signum() > 0)
			.sorted(Comparator.comparing((Balance balance) -> balance.amount).reversed())
			.map(balance -> new Owed(balance.name, balance.amount))
			.toList();
	}

	/** What each customer owes: what she didn't pay for sales, less what she paid since. Names match ignoring case. */
	private Map<String, Balance> balances(Long ownerId) {
		Map<String, Balance> balances = new LinkedHashMap<>();
		for (LedgerEntry entry : entries.findByOwnerIdAndCustomerIsNotNullOrderById(ownerId)) {
			Balance balance = balances.computeIfAbsent(key(entry.getCustomer()),
					name -> new Balance(entry.getCustomer()));
			balance.name = entry.getCustomer();
			if (entry.getType() == EntryType.SALE && entry.getOwed() != null) {
				balance.add(entry.getOwed());
			}
			else if (entry.getType() == EntryType.PAYMENT) {
				balance.add(entry.getAmount().negate());
			}
		}
		return balances;
	}

	private static String key(String customer) {
		return customer.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
	}

	private static final class Balance {

		/** The latest spelling she used. */
		private String name;

		private BigDecimal amount = BigDecimal.ZERO;

		Balance(String name) {
			this.name = name;
		}

		void add(BigDecimal change) {
			amount = amount.add(change);
		}

	}

	private static LedgerEntry payment(Account owner, EntryController.Line line, LocalDate date, String originalText,
			Map<String, Balance> balances) {
		require(line.customer() != null && !line.customer().isBlank(), "Say who paid");
		require(line.amount() != null && line.amount().signum() > 0, "Enter the amount paid");
		String customer = line.customer().strip();
		Balance balance = balances.get(key(customer));
		require(balance != null && balance.amount.signum() > 0, customer + " doesn't owe you anything");
		require(line.amount().compareTo(balance.amount) <= 0, customer + " only owes ₹" + balance.amount.toPlainString());
		balance.add(line.amount().negate());
		return new LedgerEntry(owner, EntryType.PAYMENT, null, balance.name, null, null, line.amount(), balance.name, null,
				date, originalText);
	}

	public Today today(Long ownerId) {
		LocalDate today = LocalDate.now(INDIA);
		return new Today(entries.totalAmount(ownerId, EntryType.SALE, today),
				entries.totalAmount(ownerId, EntryType.PURCHASE, today));
	}

	private static LedgerEntry purchase(Account owner, EntryController.Line line, LocalDate date,
			String originalText) {
		require(line.itemName() != null && !line.itemName().isBlank(), "Say what was bought");
		require(line.amount() != null, "Enter the amount paid");
		return new LedgerEntry(owner, EntryType.PURCHASE, null, line.itemName().strip(), line.quantity(),
				line.unit(), line.amount(), null, null, date, originalText);
	}

	private LedgerEntry stockEntry(Account owner, EntryController.Line line, LocalDate date, String originalText) {
		boolean sale = line.type() == EntryType.SALE;
		require(line.productId() != null, "Choose a product");
		require(line.quantity() != null, "Enter how many");
		require(!sale || line.amount() != null, "Enter the sale amount");
		require(!sale || line.owed() == null || line.owed().compareTo(line.amount()) <= 0,
				"The amount still owed can't be more than the sale");
		Product product = products.findByIdAndOwnerId(line.productId(), owner.getId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found"));
		product.changeStock(sale ? line.quantity().negate() : line.quantity());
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
