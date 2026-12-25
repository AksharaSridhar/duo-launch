package com.duolaunch.entry;

import com.duolaunch.account.Account;
import com.duolaunch.account.AccountRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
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

	public List<DraftEntry> understand(Long ownerId, String text) {
		return parser.parse(text, products.findByOwnerIdOrderByName(ownerId));
	}

	/** Saves every line or none of them. */
	@Transactional
	public List<LedgerEntry> confirm(Long ownerId, String originalText, List<EntryController.Line> lines) {
		Account owner = accounts.getReferenceById(ownerId);
		LocalDate today = LocalDate.now(INDIA);
		List<LedgerEntry> saved = new ArrayList<>();
		for (EntryController.Line line : lines) {
			LocalDate date = line.entryDate() == null ? today : line.entryDate();
			require(!date.isAfter(today) && !date.isBefore(today.minusDays(31)), "Choose a day in the last month");
			saved.add(entries.save(line.type() == EntryType.PURCHASE ? purchase(owner, line, date, originalText)
					: stockEntry(owner, line, date, originalText)));
		}
		return saved;
	}

	public List<LedgerEntry> recent(Long ownerId) {
		return entries.findTop20ByOwnerIdOrderByIdDesc(ownerId);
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
