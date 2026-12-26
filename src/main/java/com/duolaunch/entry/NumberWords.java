package com.duolaunch.entry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns spoken numbers into digits: "two hundred and fifty", "ஐநூறு", "நூத்தி ஐம்பது", "rendu", "a dozen",
 * "அரை கிலோ", "2k". Works on text that is already lower case.
 */
final class NumberWords {

	private static final Map<String, Integer> VALUES = Map.ofEntries(
			// English
			Map.entry("one", 1), Map.entry("two", 2), Map.entry("three", 3), Map.entry("four", 4),
			Map.entry("five", 5), Map.entry("six", 6), Map.entry("seven", 7), Map.entry("eight", 8),
			Map.entry("nine", 9), Map.entry("ten", 10), Map.entry("eleven", 11), Map.entry("twelve", 12),
			Map.entry("thirteen", 13), Map.entry("fourteen", 14), Map.entry("fifteen", 15), Map.entry("sixteen", 16),
			Map.entry("seventeen", 17), Map.entry("eighteen", 18), Map.entry("nineteen", 19), Map.entry("twenty", 20),
			Map.entry("thirty", 30), Map.entry("forty", 40), Map.entry("fifty", 50), Map.entry("sixty", 60),
			Map.entry("seventy", 70), Map.entry("eighty", 80), Map.entry("ninety", 90),
			// Tamil, written and spoken forms
			Map.entry("ஒன்று", 1), Map.entry("ஒண்ணு", 1), Map.entry("ஒன்னு", 1), Map.entry("ஒரு", 1),
			Map.entry("இரண்டு", 2), Map.entry("ரெண்டு", 2), Map.entry("இரெண்டு", 2), Map.entry("மூன்று", 3),
			Map.entry("மூணு", 3), Map.entry("நான்கு", 4), Map.entry("நாலு", 4), Map.entry("ஐந்து", 5),
			Map.entry("அஞ்சு", 5), Map.entry("ஆறு", 6), Map.entry("ஏழு", 7), Map.entry("எட்டு", 8),
			Map.entry("ஒன்பது", 9), Map.entry("பத்து", 10), Map.entry("பதினொன்று", 11), Map.entry("பதினொண்ணு", 11),
			Map.entry("பன்னிரண்டு", 12), Map.entry("பன்னெண்டு", 12), Map.entry("பதிமூன்று", 13),
			Map.entry("பதிமூணு", 13), Map.entry("பதினான்கு", 14), Map.entry("பதினாலு", 14),
			Map.entry("பதினைந்து", 15), Map.entry("பதினஞ்சு", 15), Map.entry("பதினாறு", 16), Map.entry("பதினேழு", 17),
			Map.entry("பதினெட்டு", 18), Map.entry("பத்தொன்பது", 19), Map.entry("இருபது", 20),
			Map.entry("இருபத்தி", 20), Map.entry("முப்பது", 30), Map.entry("முப்பத்தி", 30),
			Map.entry("நாற்பது", 40), Map.entry("நாப்பது", 40), Map.entry("நாற்பத்தி", 40), Map.entry("நாப்பத்தி", 40),
			Map.entry("ஐம்பது", 50), Map.entry("ஐம்பத்தி", 50), Map.entry("அறுபது", 60), Map.entry("அறுபத்தி", 60),
			Map.entry("எழுபது", 70), Map.entry("எழுபத்தி", 70), Map.entry("எண்பது", 80), Map.entry("எண்பத்தி", 80),
			Map.entry("தொண்ணூறு", 90), Map.entry("தொண்ணூத்தி", 90), Map.entry("நூறு", 100), Map.entry("நூத்தி", 100),
			Map.entry("நூற்றி", 100), Map.entry("இருநூறு", 200), Map.entry("இருநூத்தி", 200),
			Map.entry("முந்நூறு", 300), Map.entry("முன்னூறு", 300), Map.entry("முன்னூத்தி", 300),
			Map.entry("நானூறு", 400), Map.entry("நானூத்தி", 400), Map.entry("ஐநூறு", 500), Map.entry("ஐநூத்தி", 500),
			Map.entry("அறுநூறு", 600), Map.entry("அறுநூத்தி", 600), Map.entry("எழுநூறு", 700),
			Map.entry("எழுநூத்தி", 700), Map.entry("எண்ணூறு", 800), Map.entry("எண்ணூத்தி", 800),
			Map.entry("தொள்ளாயிரம்", 900), Map.entry("ஆயிரம்", 1000), Map.entry("ஆயிரத்தி", 1000),
			Map.entry("ரெண்டாயிரம்", 2000), Map.entry("இரண்டாயிரம்", 2000), Map.entry("மூவாயிரம்", 3000),
			Map.entry("மூணாயிரம்", 3000), Map.entry("நாலாயிரம்", 4000), Map.entry("ஐயாயிரம்", 5000),
			Map.entry("அஞ்சாயிரம்", 5000), Map.entry("பத்தாயிரம்", 10000),
			// Tamil written in English letters
			Map.entry("onnu", 1), Map.entry("rendu", 2), Map.entry("moonu", 3), Map.entry("naalu", 4),
			Map.entry("anju", 5), Map.entry("aaru", 6), Map.entry("ezhu", 7), Map.entry("ettu", 8),
			Map.entry("ombodhu", 9), Map.entry("ombadhu", 9), Map.entry("pathu", 10), Map.entry("iruvadhu", 20),
			Map.entry("irubathu", 20), Map.entry("aimbadhu", 50), Map.entry("aimbathu", 50), Map.entry("nooru", 100),
			Map.entry("noothi", 100), Map.entry("ainooru", 500), Map.entry("aayiram", 1000));

	/** Words that multiply what came before: "two hundred", "five thousand". */
	private static final Map<String, Integer> MULTIPLIERS = Map.of("hundred", 100, "thousand", 1000, "lakh", 100000,
			"lakhs", 100000, "லட்சம்", 100000);

	private static final Map<String, String> HALVES = Map.of("half", "0.5", "அரை", "0.5", "ஒன்றரை", "1.5",
			"ஒண்ணரை", "1.5", "ரெண்டரை", "2.5", "இரண்டரை", "2.5", "arai", "0.5");

	private static final Pattern WORD = Pattern.compile("^([\\p{L}\\p{M}]+?)(-?க்கு)?([.,;!?]*)$");

	private static final Pattern DOZEN = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s+(?:dozens?|டஜன்)");

	private static final Pattern THOUSANDS = Pattern.compile("(?:₹\\s*)?(\\d+(?:\\.\\d+)?)\\s?k(?![\\p{L}\\p{M}])");

	private NumberWords() {
	}

	static String toDigits(String text) {
		String[] tokens = text.split(" ");
		List<String> out = new ArrayList<>();
		long total = 0;
		long current = 0;
		boolean inNumber = false;
		String suffix = "";
		for (int i = 0; i < tokens.length; i++) {
			String token = tokens[i];
			Matcher word = WORD.matcher(token);
			String core = word.matches() ? withoutTo(word.group(1)) : null;
			String after = word.matches() ? (word.group(2) == null ? "" : word.group(2)) + word.group(3) : "";
			String next = i + 1 < tokens.length ? bare(tokens[i + 1]) : null;
			Integer value = core == null ? null : VALUES.get(core);
			Integer multiplier = core == null ? null : MULTIPLIERS.get(core);
			if (core != null && core.equals("a") && next != null
					&& (MULTIPLIERS.containsKey(next) || next.startsWith("dozen"))) {
				value = 1;
			}
			// "Hundred pending" is 100. "2 hundred" is left for the digit before it.
			if (multiplier != null && !inNumber && (i == 0 || !tokens[i - 1].matches("₹?[\\d.]+"))) {
				value = multiplier;
				multiplier = null;
			}
			// "two hundred and fifty": the "and" belongs to the number.
			if (inNumber && core != null && core.equals("and") && current % 100 == 0 && next != null
					&& VALUES.containsKey(next) && VALUES.get(next) < 100 && after.isEmpty()) {
				continue;
			}
			if (multiplier != null && inNumber) {
				current = (current == 0 ? 1 : current) * multiplier;
				if (multiplier >= 1000) {
					total += current;
					current = 0;
				}
				suffix = after;
				if (!after.isEmpty()) {
					out.add(flush(total, current) + suffix);
					total = current = 0;
					inNumber = false;
					suffix = "";
				}
				continue;
			}
			if (value != null) {
				long sum = total + current;
				if (inNumber && !fits(sum, value)) {
					out.add(flush(total, current) + suffix);
					total = current = 0;
				}
				current += value;
				inNumber = true;
				suffix = after;
				if (!after.isEmpty()) {
					out.add(flush(total, current) + suffix);
					total = current = 0;
					inNumber = false;
					suffix = "";
				}
				continue;
			}
			if (inNumber) {
				out.add(flush(total, current) + suffix);
				total = current = 0;
				inNumber = false;
				suffix = "";
			}
			if (core != null && HALVES.containsKey(core)) {
				out.add(HALVES.get(core) + after);
				continue;
			}
			out.add(token);
		}
		if (inNumber) {
			out.add(flush(total, current) + suffix);
		}
		String digits = String.join(" ", out);
		digits = replaceAll(DOZEN, digits, match -> new BigDecimal(match.group(1)).multiply(BigDecimal.valueOf(12)));
		// Spoken "k" is always money: "2k" is ₹2000.
		Matcher thousands = THOUSANDS.matcher(digits);
		StringBuilder withRupees = new StringBuilder();
		while (thousands.find()) {
			String rupees = new BigDecimal(thousands.group(1)).multiply(BigDecimal.valueOf(1000))
				.stripTrailingZeros()
				.toPlainString();
			thousands.appendReplacement(withRupees, "₹" + rupees);
		}
		thousands.appendTail(withRupees);
		return withRupees.toString();
	}

	/** "twenty five" and "ஐநூறு ஐம்பது" add up; "five six" are two numbers. */
	private static boolean fits(long sum, long value) {
		if (sum == 0) {
			return true;
		}
		long place = 1;
		while (sum % (place * 10) == 0) {
			place *= 10;
		}
		return value < place;
	}

	/** "ஆயிரத்துக்கு" (for a thousand) is "ஆயிரம்" with an ending that changes its last letter. */
	private static String withoutTo(String word) {
		String number = word.replaceAll("த்து$", "ம்");
		return VALUES.containsKey(number) || MULTIPLIERS.containsKey(number) ? number : word;
	}

	private static String flush(long total, long current) {
		return Long.toString(total + current);
	}

	private static String bare(String token) {
		Matcher word = WORD.matcher(token);
		return word.matches() ? word.group(1) : token;
	}

	private static String replaceAll(Pattern pattern, String text,
			java.util.function.Function<Matcher, BigDecimal> value) {
		Matcher match = pattern.matcher(text);
		StringBuilder out = new StringBuilder();
		while (match.find()) {
			match.appendReplacement(out, value.apply(match).stripTrailingZeros().toPlainString());
		}
		match.appendTail(out);
		return out.toString();
	}

}
