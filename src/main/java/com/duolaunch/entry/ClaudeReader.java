package com.duolaunch.entry;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;
import java.util.Optional;

/** Asks Claude what happened in her message. Kept apart from the SDK so tests can stand in for Claude. */
interface ClaudeReader {

	boolean ready();

	/** Throws {@link ClaudeException} if Claude can't be reached or doesn't answer. */
	Reading read(String instructions, String message);

	enum Kind {

		SALE, PURCHASE, MADE, PAYMENT, UNCLEAR

	}

	record Reading(List<Line> lines) {
	}

	/** Optional fields are nullable in the schema, so Claude can say "she didn't say". */
	record Line(@JsonPropertyDescription("SALE, PURCHASE, MADE, PAYMENT, or UNCLEAR when you can't tell") Kind type,
			@JsonPropertyDescription("Id of the matching product from her list, or null") Optional<Long> productId,
			@JsonPropertyDescription("The thing, in her words") Optional<String> item,
			@JsonPropertyDescription("How many, as a number, or null if she didn't say") Optional<Double> quantity,
			@JsonPropertyDescription("kg, g, litre, packet, piece, metre, ball, pair, box, bottle or set; null for anything else") Optional<String> unit,
			@JsonPropertyDescription("Rupees for the whole line, only if she said that total") Optional<Double> totalAmount,
			@JsonPropertyDescription("Rupees for each one, only if she said a price for each") Optional<Double> pricePerItem,
			@JsonPropertyDescription("The customer's name, if she named one") Optional<String> customer,
			@JsonPropertyDescription("Rupees the customer has not paid yet, only if she said so") Optional<Double> unpaid,
			@JsonPropertyDescription("1 for yesterday, 2 for the day before, and so on; null for today") Optional<Integer> daysAgo) {
	}

	class ClaudeException extends RuntimeException {

		ClaudeException(String message) {
			super(message);
		}

		ClaudeException(String message, Throwable cause) {
			super(message, cause);
		}

	}

}
