package com.duolaunch.entry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * What the app understood from one part of a message. Nothing is saved until she confirms it.
 *
 * @param customer who bought, when she named them
 * @param owed rupees of this sale the customer still has to pay
 * @param entryDate the day it happened, when she said one such as "yesterday"; empty means today
 */
public record DraftEntry(EntryType type, Long productId, String itemName, BigDecimal quantity, String unit,
		BigDecimal amount, String customer, BigDecimal owed, LocalDate entryDate, List<Problem> problems) {

	/** The same payment, from the customer as her records name them. */
	DraftEntry from(String payer) {
		return new DraftEntry(type, productId, payer, quantity, unit, amount, payer, owed, entryDate, problems);
	}

	public enum Problem {

		UNKNOWN_TYPE, UNKNOWN_PRODUCT, MISSING_QUANTITY, MISSING_AMOUNT, MISSING_ITEM, MISSING_CUSTOMER

	}

}
