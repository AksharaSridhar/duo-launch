package com.duolaunch.entry;

import com.duolaunch.entry.DraftEntry.Problem;
import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/**
 * Reads short English and Tamil sentences with fixed rules, so the app works without an API key.
 * It doesn't understand number words, dates such as "yesterday", or misspelt product names.
 */
@Component("ruleBasedEntryParser")
public class RuleBasedEntryParser implements EntryParser {

	private static final String NUMBER = "(\\d+(?:\\.\\d+)?)";

	private static final Pattern AMOUNT = Pattern
		.compile("₹\\s*" + NUMBER + "|" + NUMBER + "\\s*(?:rupees?|rs|ரூபாய்\\S*|ரூபாய\\S*|ரூ)(?![\\p{L}\\p{M}])");

	private static final Pattern EACH = Pattern.compile("(?<![\\p{L}\\p{M}])(each|apiece|per\\s+\\p{L}+|ஒவ்வொன்றும்)");

	private static final Pattern FIRST_NUMBER = Pattern.compile(NUMBER);

	private static final Pattern TAMIL = Pattern.compile("\\p{IsTamil}");

	private static final Map<EntryType, List<String>> VERB_STARTS = Map.of(
			EntryType.SALE, List.of("sold", "sell", "sale", "vith", "vitt", "விற்ற", "வித்த", "விற்பனை"),
			EntryType.PURCHASE, List.of("bought", "buy", "purchase", "spent", "paid", "vaang", "vang", "வாங்கி", "செலவ"),
			EntryType.MADE, List.of("made", "make", "prepared", "cooked", "stitched", "sewed", "crocheted", "senj",
					"செய்த", "செஞ்ச", "தயாரி", "தைத்தே", "பின்னினே"));

	private static final Map<String, String> UNITS = Map.ofEntries(Map.entry("kg", "kg"), Map.entry("kgs", "kg"),
			Map.entry("kilo", "kg"), Map.entry("kilos", "kg"), Map.entry("கிலோ", "kg"), Map.entry("g", "g"),
			Map.entry("grams", "g"), Map.entry("gram", "g"), Map.entry("கிராம்", "g"), Map.entry("litre", "litre"),
			Map.entry("litres", "litre"), Map.entry("liter", "litre"), Map.entry("liters", "litre"),
			Map.entry("லிட்டர்", "litre"), Map.entry("packet", "packet"), Map.entry("packets", "packet"),
			Map.entry("பாக்கெட்", "packet"), Map.entry("பாக்கெட்டுகள்", "packet"), Map.entry("piece", "piece"),
			Map.entry("pieces", "piece"), Map.entry("metre", "metre"), Map.entry("metres", "metre"),
			Map.entry("meter", "metre"), Map.entry("meters", "metre"), Map.entry("மீட்டர்", "metre"),
			Map.entry("ball", "ball"), Map.entry("balls", "ball"), Map.entry("பந்து", "ball"),
			Map.entry("pair", "pair"), Map.entry("pairs", "pair"), Map.entry("ஜோடி", "pair"));

	private static final Set<String> FILLER = Set.of("i", "we", "today", "for", "of", "at", "on", "the", "a", "an",
			"some", "worth", "to", "and", "நான்", "இன்று", "இன்னிக்கு");

	@Override
	public List<DraftEntry> parse(String text, List<Product> products) {
		String clean = normalise(text).replaceAll("(?<!\\p{L})(?:rs\\.?|inr)\\s*(?=\\d)", "₹")
			.replaceAll("(?<=\\d),(?=\\d)", "");
		List<String> clauses = Arrays.stream(
				clean.split("[,;!?\\n]+|\\.(?!\\d)|\\s(?:and|மற்றும்)\\s"))
			.map(String::strip)
			.filter(clause -> !clause.isEmpty())
			.toList();
		List<EntryType> types = fillMissingTypes(clauses.stream().map(this::findType).toList(),
				TAMIL.matcher(clean).find());
		List<DraftEntry> drafts = new ArrayList<>();
		for (int i = 0; i < clauses.size(); i++) {
			drafts.add(read(clauses.get(i), types.get(i), products));
		}
		return drafts;
	}

	private DraftEntry read(String clause, EntryType type, List<Product> products) {
		BigDecimal amount = null;
		Matcher amountMatch = AMOUNT.matcher(clause);
		String rest = clause;
		if (amountMatch.find()) {
			amount = new BigDecimal(amountMatch.group(1) != null ? amountMatch.group(1) : amountMatch.group(2));
			rest = amountMatch.replaceFirst(" ");
		}
		boolean each = EACH.matcher(rest).find();
		rest = EACH.matcher(rest).replaceAll(" ");

		BigDecimal quantity = null;
		Matcher quantityMatch = FIRST_NUMBER.matcher(rest);
		if (quantityMatch.find()) {
			quantity = new BigDecimal(quantityMatch.group(1));
			rest = quantityMatch.replaceFirst(" ");
		}
		if (each && amount != null && quantity != null) {
			amount = amount.multiply(quantity);
		}

		String unit = null;
		List<String> itemWords = new ArrayList<>();
		for (String word : rest.strip().split("\\s+")) {
			if (UNITS.containsKey(word)) {
				unit = UNITS.get(word);
			}
			else if (!word.isEmpty() && !FILLER.contains(word) && findType(word) == null) {
				itemWords.add(word);
			}
		}
		String itemName = String.join(" ", itemWords);

		// A purchase is an ingredient or a bill, even when its name contains a product's name.
		Product product = type == EntryType.PURCHASE ? null : findProduct(clause, products);
		if (product != null) {
			itemName = product.getName();
			if (type == EntryType.SALE && amount == null && quantity != null) {
				amount = product.getPrice().multiply(quantity);
			}
		}
		return new DraftEntry(type, product == null ? null : product.getId(), itemName, quantity, unit, amount, null,
				null, findProblems(type, product, itemName, quantity, amount));
	}

	static List<Problem> findProblems(EntryType type, Product product, String itemName, BigDecimal quantity,
			BigDecimal amount) {
		List<Problem> problems = new ArrayList<>();
		if (type == null) {
			problems.add(Problem.UNKNOWN_TYPE);
		}
		if (type == EntryType.PURCHASE) {
			if (itemName == null || itemName.isBlank()) {
				problems.add(Problem.MISSING_ITEM);
			}
		}
		else {
			if (product == null) {
				problems.add(Problem.UNKNOWN_PRODUCT);
			}
			if (quantity == null) {
				problems.add(Problem.MISSING_QUANTITY);
			}
		}
		if (type != EntryType.MADE && amount == null) {
			problems.add(Problem.MISSING_AMOUNT);
		}
		return problems;
	}

	private EntryType findType(String clause) {
		for (String word : clause.split("\\s+")) {
			for (var verb : VERB_STARTS.entrySet()) {
				if (verb.getValue().stream().anyMatch(word::startsWith)) {
					return verb.getKey();
				}
			}
		}
		return null;
	}

	/** "Sold 10 murukku, 5 adhirasam" has one verb for both. Tamil puts it last, English first. */
	private static List<EntryType> fillMissingTypes(List<EntryType> found, boolean tamil) {
		List<EntryType> filled = new ArrayList<>();
		for (int i = 0; i < found.size(); i++) {
			EntryType before = found.subList(0, i + 1).stream().filter(t -> t != null).reduce((a, b) -> b).orElse(null);
			EntryType after = found.subList(i, found.size()).stream().filter(t -> t != null).findFirst().orElse(null);
			EntryType first = tamil ? after : before;
			filled.add(first != null ? first : tamil ? before : after);
		}
		return filled;
	}

	private static Product findProduct(String clause, List<Product> products) {
		record Name(String text, Product product) {
		}
		return products.stream()
			.flatMap(product -> Stream.of(product.getName(), product.getTamilName())
				.filter(name -> name != null && !name.isBlank())
				.map(name -> new Name(normalise(name), product)))
			.filter(name -> Pattern.compile("(?<![\\p{L}\\p{M}])" + Pattern.quote(name.text())).matcher(clause).find())
			.max(Comparator.comparingInt(name -> name.text().length()))
			.map(Name::product)
			.orElse(null);
	}

	private static String normalise(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFC)
			.toLowerCase(Locale.ROOT)
			.replaceAll("(?<=\\d)(?=\\p{L})", " ")
			.replaceAll("[ \\t]+", " ")
			.strip();
	}

}
