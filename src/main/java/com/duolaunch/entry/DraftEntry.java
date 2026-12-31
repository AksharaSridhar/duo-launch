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
 * @param restocked for a return, false when she said it was damaged; empty for anything else
 * @param ai true when generative AI read it, because the fixed rules could not
 * @param discount money off the usual price, already taken off the amount; empty when she gave none or named a price
 */
public record DraftEntry(EntryType type, Long productId, String itemName, BigDecimal quantity, String unit,
		BigDecimal amount, String customer, BigDecimal owed, LocalDate entryDate, List<Problem> problems,
		Boolean restocked, boolean ai, Discount discount) {

	DraftEntry(EntryType type, Long productId, String itemName, BigDecimal quantity, String unit, BigDecimal amount,
			String customer, BigDecimal owed, LocalDate entryDate, List<Problem> problems) {
		this(type, productId, itemName, quantity, unit, amount, customer, owed, entryDate, problems, null, false, null);
	}

	/** The same, on this day. When she named a day that could be any of several, she is asked. */
	DraftEntry on(LocalDate day, boolean unsure) {
		List<Problem> withDay = unsure
				? java.util.stream.Stream.concat(problems.stream(), java.util.stream.Stream.of(Problem.UNKNOWN_DAY)).toList()
				: problems;
		return new DraftEntry(type, productId, itemName, quantity, unit, amount, customer, owed, day, withDay, restocked,
				ai, discount);
	}

	/** The same payment, from the customer as her records name them. */
	DraftEntry from(String payer) {
		return new DraftEntry(type, productId, payer, quantity, unit, amount, payer, owed, entryDate, problems, restocked, ai,
				discount);
	}

	/** The same return, from the customer as her records name them, for this much money. */
	DraftEntry returned(String by, BigDecimal value) {
		return new DraftEntry(type, productId, itemName, quantity, unit, value, by, owed, entryDate,
				value == null ? problems
						: problems.stream().filter(problem -> problem != Problem.MISSING_AMOUNT).toList(),
				restocked, ai, discount);
	}

	DraftEntry readByAi() {
		return new DraftEntry(type, productId, itemName, quantity, unit, amount, customer, owed, entryDate, problems,
				restocked, true, discount);
	}

	public enum Problem {

		UNKNOWN_TYPE, UNKNOWN_PRODUCT, MISSING_QUANTITY, MISSING_AMOUNT, MISSING_ITEM, MISSING_CUSTOMER, UNKNOWN_DAY

	}

}
