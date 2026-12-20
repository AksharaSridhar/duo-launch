package com.duolaunch.entry;

import java.math.BigDecimal;
import java.util.List;

/** What the app understood from one part of a message. Nothing is saved until she confirms it. */
public record DraftEntry(EntryType type, Long productId, String itemName, BigDecimal quantity, String unit,
		BigDecimal amount, List<Problem> problems) {

	public enum Problem {

		UNKNOWN_TYPE, UNKNOWN_PRODUCT, MISSING_QUANTITY, MISSING_AMOUNT, MISSING_ITEM

	}

}
