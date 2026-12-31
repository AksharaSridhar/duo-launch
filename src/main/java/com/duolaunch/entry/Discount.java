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
 * @param everyone true when it is for every sale she told of, as in "10% discount for both"
 */
public record Discount(BigDecimal value, boolean percent, boolean each, boolean everyone) {

	private static final String NUMBER = "(\\d+(?:\\.\\d+)?)";

	private static final String PERCENT = "\\s*(?:%|percent\\b|per cent\\b|சதவீத\\S*|சதவிகித\\S*|பர்சென்ட்)";

	private static final String RUPEES = "(?:₹\\s*" + NUMBER + "|" + NUMBER + "\\s*(?:rupees?|rs|roob\\w*|ruba\\w*|ரூபாய்|ரூபா|ரூ))";

	private static final String WORD = "(?:discount\\b|off\\b|தள்ளுபடி\\S*|டிஸ்கவுண்ட்\\S*)";

	/** "At half price", "பாதி விலைக்கு". The numbers are digits already. */
	private static final Pattern HALF = Pattern.compile("(?:\\b(?:at|for)\\s+)?(?:\\b(?:half|0\\.5)\\s+(?:the\\s+)?(?:price|rate)\\b"
			+ "|(?:பாதி|0\\.5|அரை)\\s+(?:விலை|ரேட்)[\\p{L}\\p{M}]*|\\bpaa?dh?i\\s+(?:vilai|rate)\\w*)");

	/** "₹50 less", "50 ரூபாய் கம்மியா", "10% குறைச்சு". A small number alone is more likely a count: "2 less". */
	private static final Pattern LESS = Pattern.compile("(?:\\bfor\\s+)?(?<![\\d.])(?:" + NUMBER + "(" + PERCENT + ")|" + RUPEES
			+ "|(\\d{2,}))\\s*(?:(?:less|cheaper)\\b(?!\\s+than)"
			+ "|(?:கம்மியா|கம்மி|குறைச்ச|குறைத்த|குறைவா|கழிச்ச|கழித்த)[\\p{L}\\p{M}]*|(?:kammi|k[ou]rai[cs])\\w*)"
			+ "(?:\\s+(?:பண்ணி|செய்து|panni))?");

	/** "10% off for both Devi and Priya": who they are was said with what they bought. */
	private static final Pattern BOTH_NAMED = Pattern
		.compile("(\\b(?:discount|off|less)\\s+(?:for|to)\\s+both)\\s+\\p{L}+\\s+and\\s+\\p{L}+");

	private static final Pattern EVERYONE = Pattern.compile("\\b(?:for|to|on)\\s+(?:both|all|everyone|everybody)"
			+ "(?:\\s+of\\s+them|\\s+customers)?(?=\\s*$|\\s+(?:₹|\\d))|\\b(?:gave|giving)\\s+(?:them\\s+)?both(?:\\s+of\\s+them)?\\b"
			+ "|\\bboth\\s*$|(?:2|ரெண்டு|இரண்டு|3|மூணு)\\s+பேருக்கும்|இருவருக்கும்|எல்லாருக்கும்|எல்லோருக்கும்|அனைவருக்கும்"
			+ "|\\b2\\s+per(?:u|ukkum)\\b|\\bell(?:a|o)rukkum\\b");

	/** With the small words around it, so that nothing is left hanging when it is taken out. */
	private static final Pattern SAID = Pattern.compile("(?:\\b(?:(?:i|we)\\s+)?(?:gave|giving|given)\\s+(?:(?:her|him|them)\\s+)?)?"
			+ "(?:\\b(?:with|at|after|for|less)\\s+)?(?:\\ba\\s+)?(?:"
			+ NUMBER + PERCENT + "\\s*(?:" + WORD + "|less\\b)|\\bdiscount of " + NUMBER + PERCENT
			+ "|" + RUPEES + "\\s*" + WORD + "|\\bdiscount of " + RUPEES + ")"
			+ "(\\s+(?:on\\s+|for\\s+)?(?:each|apiece|per\\s+\\p{L}+))?"
			+ "(?:\\s+(?:கொடுத்து|குடுத்து|போட்டு|கொடுத்தேன்|குடுத்தேன்|k[ou]d?uth?(?:u|en)\\b|pott?u\\b))?");

	/** Other ways of saying it, as "50% off" or "₹50 off", so that one rule reads them all. */
	static String inPlainWords(String text) {
		String plain = BOTH_NAMED.matcher(HALF.matcher(text).replaceAll("50% off")).replaceAll("$1");
		return LESS.matcher(plain).replaceAll(said -> {
			String rupees = said.group(3) != null ? said.group(3) : said.group(4) != null ? said.group(4) : said.group(5);
			return Matcher.quoteReplacement(said.group(1) != null ? said.group(1) + "% off" : "₹" + rupees + " off");
		});
	}

	/** The discount in this part of what she said, or null. */
	static Discount in(String clause) {
		Matcher said = SAID.matcher(clause);
		if (!said.find()) {
			return null;
		}
		for (int group = 1; group <= 6; group++) {
			if (said.group(group) != null) {
				return new Discount(new BigDecimal(said.group(group)), group <= 2, said.group(7) != null,
						EVERYONE.matcher(clause).find());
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
		String rest = SAID.matcher(clause).find() ? EVERYONE.matcher(SAID.matcher(clause).replaceAll(" ")).replaceAll(" ") : clause;
		return rest.replaceAll("\\s+", " ").strip();
	}

	/** What is left to pay, or null when more comes off than the whole price. */
	BigDecimal off(BigDecimal price, BigDecimal quantity) {
		BigDecimal less = percent ? price.multiply(value).movePointLeft(2) : each ? value.multiply(quantity) : value;
		BigDecimal left = price.subtract(less).setScale(2, RoundingMode.HALF_UP);
		return left.signum() < 0 ? null : left;
	}

}
