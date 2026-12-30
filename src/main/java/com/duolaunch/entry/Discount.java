package com.duolaunch.entry;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Money off the usual price: "10% discount", "₹20 off", "10% தள்ளுபடி".
 *
 * @param value the number she said
 * @param percent true for so many in every hundred, false for rupees
 * @param each true when the rupees come off every one, as in "₹5 off each"
 */
record Discount(BigDecimal value, boolean percent, boolean each) {

	private static final String NUMBER = "(\\d+(?:\\.\\d+)?)";

	private static final String PERCENT = "\\s*(?:%|percent\\b|per cent\\b|சதவீத\\S*|சதவிகித\\S*|பர்சென்ட்)";

	private static final String RUPEES = "(?:₹\\s*" + NUMBER + "|" + NUMBER + "\\s*(?:rupees?|rs|ரூபாய்|ரூபா|ரூ))";

	private static final String WORD = "(?:discount\\b|off\\b|தள்ளுபடி\\S*|டிஸ்கவுண்ட்\\S*)";

	/** With the small words around it, so that nothing is left hanging when it is taken out. */
	private static final Pattern SAID = Pattern.compile("(?:\\b(?:(?:i|we)\\s+)?(?:gave|giving|given)\\s+(?:(?:her|him|them)\\s+)?)?"
			+ "(?:\\b(?:with|at|after|for|less)\\s+)?(?:\\ba\\s+)?(?:"
			+ NUMBER + PERCENT + "\\s*(?:" + WORD + "|less\\b)|\\bdiscount of " + NUMBER + PERCENT
			+ "|" + RUPEES + "\\s*" + WORD + "|\\bdiscount of " + RUPEES + ")"
			+ "(\\s+(?:on\\s+|for\\s+)?(?:each|apiece|per\\s+\\p{L}+))?"
			+ "(?:\\s+(?:கொடுத்து|குடுத்து|போட்டு|கொடுத்தேன்|குடுத்தேன்|k[ou]d?uth?(?:u|en)\\b|pott?u\\b))?");

	/** The discount in this part of what she said, or null. */
	static Discount in(String clause) {
		Matcher said = SAID.matcher(clause);
		if (!said.find()) {
			return null;
		}
		for (int group = 1; group <= 6; group++) {
			if (said.group(group) != null) {
				return new Discount(new BigDecimal(said.group(group)), group <= 2, said.group(7) != null);
			}
		}
		return null;
	}

	/** What she said after it: "on the bags" in "10% off on the bags". */
	static String after(String clause) {
		Matcher said = SAID.matcher(clause);
		return said.find() ? clause.substring(said.end()) : "";
	}

	/** Whether it can be taken off several things. ₹20 off a whole sale can't, or it would come off twice. */
	boolean canBeShared() {
		return percent || each;
	}

	static String without(String clause) {
		return SAID.matcher(clause).replaceAll(" ").replaceAll("\\s+", " ").strip();
	}

	/** What is left to pay, or null when more comes off than the whole price. */
	BigDecimal off(BigDecimal price, BigDecimal quantity) {
		BigDecimal less = percent ? price.multiply(value).movePointLeft(2) : each ? value.multiply(quantity) : value;
		BigDecimal left = price.subtract(less).setScale(2, RoundingMode.HALF_UP);
		return left.signum() < 0 ? null : left;
	}

}
