package com.duolaunch.entry;

import com.duolaunch.entry.EntryService.Seller;
import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Her week in a few sentences, to read or hear. Every number comes from her records. Customers are not named, as
 * the words are sent to the speech service.
 *
 * @param taAloud the Tamil words for a voice to read: voices say "₹" as the English "rupees", and "ரூபாய்" in Tamil
 */
public record WeekInWords(String en, String ta, String taAloud) {

	private static final Pattern RUPEES = Pattern.compile("₹([\\d,]+)(?:\\.(\\d\\d))?(-க்கு)?");

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	/** @param products to say the best seller's name in Tamil when she has given one */
	static WeekInWords of(BigDecimal sales, BigDecimal returned, BigDecimal salesBefore, BigDecimal spending, BigDecimal profit,
			BigDecimal collected, BigDecimal toCollect, List<Seller> best, List<Product> products) {
		List<String> en = new ArrayList<>();
		List<String> ta = new ArrayList<>();
		boolean sold = sales.signum() > 0;
		if (sold) {
			en.add("In the last 7 days, you sold things worth %s.".formatted(rupees(sales)));
			ta.add("கடந்த 7 நாட்களில் %s-க்கு விற்றிருக்கிறீர்கள்.".formatted(rupees(sales)));
			if (returned.signum() > 0) {
				en.add("That is after taking off %s for things that came back.".formatted(rupees(returned)));
				ta.add("திரும்பி வந்த %s மதிப்புள்ள பொருட்களைக் கழித்த கணக்கு இது.".formatted(rupees(returned)));
			}
			compare(sales, salesBefore, en, ta);
		}
		else if (returned.signum() > 0) {
			en.add("In the last 7 days, you sold things worth %s, and things worth %s came back."
				.formatted(rupees(sales.add(returned)), rupees(returned)));
			ta.add("கடந்த 7 நாட்களில் %s-க்கு விற்றீர்கள். %s மதிப்புள்ள பொருட்கள் திரும்பி வந்தன."
				.formatted(rupees(sales.add(returned)), rupees(returned)));
		}
		else {
			en.add("In the last 7 days, no sales were recorded.");
			ta.add("கடந்த 7 நாட்களில் விற்பனை எதுவும் பதிவாகவில்லை.");
		}
		if (spending.signum() > 0) {
			String spent = rupees(spending);
			BigDecimal left = sales.subtract(spending);
			if (!sold) {
				en.add("You spent %s.".formatted(spent));
				ta.add("%s செலவு செய்தீர்கள்.".formatted(spent));
			}
			else if (left.signum() > 0) {
				en.add("You spent %s, so %s is left.".formatted(spent, rupees(left)));
				ta.add("%s செலவு செய்தீர்கள். மீதி %s இருக்கிறது.".formatted(spent, rupees(left)));
			}
			else if (left.signum() < 0) {
				en.add("You spent %s, which is %s more than you sold.".formatted(spent, rupees(left.negate())));
				ta.add("%s செலவு செய்தீர்கள். இது விற்பனையைவிட %s அதிகம்.".formatted(spent, rupees(left.negate())));
			}
			else {
				en.add("You spent the same amount.");
				ta.add("செலவும் அதே அளவுதான்.");
			}
		}
		if (sold && profit.signum() > 0) {
			en.add("Your profit on what you sold is %s.".formatted(rupees(profit)));
			ta.add("விற்ற பொருட்களில் உங்கள் லாபம் %s.".formatted(rupees(profit)));
		}
		else if (sold && profit.signum() < 0) {
			en.add("What you sold cost %s more to make than you sold it for.".formatted(rupees(profit.negate())));
			ta.add("விற்ற பொருட்களில் உங்களுக்கு %s நஷ்டம்.".formatted(rupees(profit.negate())));
		}
		if (!best.isEmpty()) {
			Seller top = best.getFirst();
			String count = top.quantity().stripTrailingZeros().toPlainString();
			en.add("Your best seller is %s. You sold %s, for %s.".formatted(top.name(), count, rupees(top.amount())));
			ta.add("அதிகம் விற்ற பொருள் %s. %s விற்று %s வந்தது.".formatted(tamilName(top.name(), products), count,
					rupees(top.amount())));
		}
		if (collected.signum() > 0) {
			en.add("You collected %s from earlier sales.".formatted(rupees(collected)));
			ta.add("முன்பு விற்றதற்கு %s வசூலானது.".formatted(rupees(collected)));
		}
		if (toCollect.signum() > 0) {
			en.add("Customers still have to pay you %s.".formatted(rupees(toCollect)));
			ta.add("வாடிக்கையாளர்கள் இன்னும் %s தர வேண்டும்.".formatted(rupees(toCollect)));
		}
		String tamil = String.join(" ", ta);
		return new WeekInWords(String.join(" ", en), tamil, aloud(tamil));
	}

	private static void compare(BigDecimal sales, BigDecimal before, List<String> en, List<String> ta) {
		if (before.signum() <= 0) {
			return;
		}
		// Halves round up, as they do in the page's own comparison.
		int change = sales.subtract(before)
			.multiply(HUNDRED)
			.divide(before, 4, RoundingMode.HALF_UP)
			.add(new BigDecimal("0.5"))
			.setScale(0, RoundingMode.FLOOR)
			.intValue();
		if (change == 0) {
			en.add("That is about the same as the week before.");
			ta.add("முந்தைய வாரமும் கிட்டத்தட்ட இதே அளவுதான்.");
			return;
		}
		en.add("That is %d%% %s than the week before.".formatted(Math.abs(change), change > 0 ? "more" : "less"));
		ta.add("இது முந்தைய வாரத்தைவிட %d சதவீதம் %s.".formatted(Math.abs(change), change > 0 ? "அதிகம்" : "குறைவு"));
	}

	public static String tamilName(String name, List<Product> products) {
		return products.stream()
			.filter(product -> product.getName().equals(name))
			.map(Product::getTamilName)
			.filter(tamil -> tamil != null && !tamil.isBlank())
			.findFirst()
			.orElse(name);
	}

	/** "₹900-க்கு" to "900 ரூபாய்க்கு", and "₹99.50" to "99 ரூபாய் 50 பைசா". */
	public static String aloud(String tamil) {
		return RUPEES.matcher(tamil).replaceAll(money -> {
			boolean to = money.group(3) != null;
			if (money.group(2) == null) {
				return money.group(1) + " ரூபாய்" + (to ? "க்கு" : "");
			}
			return money.group(1) + " ரூபாய் " + Integer.parseInt(money.group(2)) + " பைசா" + (to ? "வுக்கு" : "");
		});
	}

	/** "₹1,23,456" or "₹99.50", grouped the Indian way. */
	public static String rupees(BigDecimal amount) {
		BigDecimal exact = amount.setScale(2, RoundingMode.HALF_UP);
		String[] parts = exact.toPlainString().split("\\.");
		String whole = parts[0].replaceAll("(\\d)(?=(\\d\\d)+\\d$)", "$1,");
		return "₹" + whole + (parts[1].equals("00") ? "" : "." + parts[1]);
	}

}
