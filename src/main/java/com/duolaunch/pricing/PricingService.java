package com.duolaunch.pricing;

import com.duolaunch.entry.EntryType;
import com.duolaunch.entry.LedgerEntry;
import com.duolaunch.entry.LedgerEntryRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Advice on the price of each of her products, from what she has really sold them for. */
@Service
public class PricingService {

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

	/** "Lately" is the last 30 days, today included. */
	private static final int DAYS = 30;

	private final ProductRepository products;

	private final LedgerEntryRepository entries;

	PricingService(ProductRepository products, LedgerEntryRepository entries) {
		this.products = products;
		this.entries = entries;
	}

	private record Sold(BigDecimal amount, BigDecimal quantity) {

		Sold plus(Sold more) {
			return new Sold(amount.add(more.amount), quantity.add(more.quantity));
		}

	}

	public List<PriceAdvice> advice(Long ownerId) {
		LocalDate today = LocalDate.now(INDIA);
		List<Product> hers = products.findByOwnerIdOrderByName(ownerId);
		Map<Long, LocalDate> priceChanged = new HashMap<>();
		hers.forEach(product -> priceChanged.put(product.getId(), product.getPriceChanged()));
		Map<Long, Sold> sold = new HashMap<>();
		for (LedgerEntry entry : entries.findByOwnerIdAndEntryDateBetween(ownerId, today.minusDays(DAYS - 1), today)) {
			// Something given away for nothing says nothing about her price.
			if (entry.getType() == EntryType.SALE && entry.getProductId() != null && entry.getQuantity() != null
					&& entry.getAmount().signum() > 0
					&& isAtThisPrice(entry.getEntryDate(), priceChanged.get(entry.getProductId()))) {
				sold.merge(entry.getProductId(), new Sold(entry.getAmount(), entry.getQuantity()), Sold::plus);
			}
		}
		return hers.stream().map(product -> {
			Sold sales = sold.get(product.getId());
			BigDecimal average = sales == null ? null
					: sales.amount().divide(sales.quantity(), 2, RoundingMode.HALF_UP);
			return PriceAdvice.of(product.getId(), product.getPrice(), product.getCost(), average);
		}).toList();
	}

	/** Sales on the day she changed it are left out too, as they may have come first. */
	private static boolean isAtThisPrice(LocalDate sold, LocalDate changed) {
		return changed == null || sold.isAfter(changed);
	}

}
