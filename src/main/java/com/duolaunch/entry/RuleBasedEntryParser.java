package com.duolaunch.entry;

import com.duolaunch.entry.DraftEntry.Problem;
import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Reads short English and Tamil sentences with fixed rules, so the app works without an API key. It handles
 * corrections ("8, no no, only 6"), a price for each one, customers buying, and money a customer still owes.
 * It doesn't understand misspelt product names.
 */
@Component("ruleBasedEntryParser")
public class RuleBasedEntryParser implements EntryParser {

	private static final String NUMBER = "(\\d+(?:\\.\\d+)?)";

	/** "₹300", "300 rupees", "300 ரூபாய்க்கு", and "ஐநூறுக்கு" (for 500) once the words are digits. */
	private static final Pattern AMOUNT = Pattern.compile("₹\\s*" + NUMBER + "|" + NUMBER
			+ "\\s*(?:rupees?|rs|ரூபாய்\\S*|ரூபாய\\S*|ரூ|-?க்கு|bucks)(?![\\p{L}\\p{M}])");

	private static final Pattern EACH = Pattern.compile("(?<![\\p{L}\\p{M}])(each|apiece|per\\s+\\p{L}+|ஒவ்வொன்றும்)");

	private static final Pattern TOTAL = Pattern.compile("total|altogether|மொத்த|சேர்த்து");

	private static final Pattern FIRST_NUMBER = Pattern.compile(NUMBER);

	private static final Pattern TAMIL = Pattern.compile("\\p{IsTamil}");

	private static final Map<EntryType, List<String>> VERB_STARTS = Map.of(
			EntryType.SALE, List.of("sold", "sell", "sale", "vith", "vitt", "vithu", "vikka", "விற்ற", "வித்த", "வித்து",
					"விற்று", "விற்பனை", "வித்தேன்", "விக்க"),
			EntryType.PURCHASE, List.of("bought", "buy", "purchase", "spent", "paid", "spend", "vaang", "vang", "selav",
					"kattin", "வாங்கி", "செலவ", "கட்டின", "கட்டிட்டே", "குடுத்தே", "கொடுத்தே"),
			EntryType.MADE, List.of("made", "make", "prepared", "cooked", "stitched", "sewed", "crocheted", "senj",
					"stitch", "baked", "knitted", "thaich", "thach", "pinnin", "seidh", "செய்த", "செஞ்ச", "சுட்டே", "தயாரி", "தைத்தே", "தைச்ச", "தைச்சு", "தச்ச", "தச்சு", "பின்னினே",
					"பின்னின"));

	private static final Map<String, String> UNITS = Map.ofEntries(Map.entry("kg", "kg"), Map.entry("kgs", "kg"),
			Map.entry("kilo", "kg"), Map.entry("kilos", "kg"), Map.entry("கிலோ", "kg"), Map.entry("g", "g"),
			Map.entry("grams", "g"), Map.entry("gram", "g"), Map.entry("கிராம்", "g"), Map.entry("litre", "litre"),
			Map.entry("litres", "litre"), Map.entry("liter", "litre"), Map.entry("liters", "litre"),
			Map.entry("லிட்டர்", "litre"), Map.entry("l", "litre"), Map.entry("ltr", "litre"), Map.entry("box", "box"),
			Map.entry("boxes", "box"), Map.entry("பெட்டி", "box"), Map.entry("bottle", "bottle"),
			Map.entry("bottles", "bottle"), Map.entry("பாட்டில்", "bottle"), Map.entry("set", "set"),
			Map.entry("sets", "set"), Map.entry("செட்", "set"), Map.entry("kgs.", "kg"), Map.entry("pcs", "piece"), Map.entry("packet", "packet"), Map.entry("packets", "packet"),
			Map.entry("பாக்கெட்", "packet"), Map.entry("பாக்கெட்டுகள்", "packet"), Map.entry("piece", "piece"),
			Map.entry("pieces", "piece"), Map.entry("metre", "metre"), Map.entry("metres", "metre"),
			Map.entry("meter", "metre"), Map.entry("meters", "metre"), Map.entry("மீட்டர்", "metre"),
			Map.entry("ball", "ball"), Map.entry("balls", "ball"), Map.entry("பந்து", "ball"),
			Map.entry("pair", "pair"), Map.entry("pairs", "pair"), Map.entry("ஜோடி", "pair"));

	private static final Set<String> FILLER = Set.of("i", "we", "my", "today", "for", "of", "at", "on", "the", "a",
			"an", "some", "worth", "to", "and", "was", "were", "is", "are", "be", "by", "her", "him", "his", "them",
			"costing", "cost", "costs", "only", "just", "also", "then", "yet", "நான்", "இன்று", "இன்னிக்கு",
			"இன்னைக்கு", "அப்புறம்", "ஆனா", "அந்த", "இன்னும்", "அவ", "அவங்க", "அவர்", "தான்", "innaiku", "innaikku",
			"inniki", "apram", "appuram", "aana", "antha", "innum", "ava", "avanga", "thaan", "naan", "total",
			"totally", "around", "about", "சுமார்", "மொத்தம்", "கிட்ட", "kitta",
			"அவள்", "அவன்", "இவ", "இவள்", "என்கிட்ட", "எங்கிட்ட", "என்னிடம்", "enkitta", "engitta", "மீதி", "still");

	/** Words that start a correction: "இல்ல இல்ல 6 தான்", "no no, only 6". */
	private static final Set<String> CORRECTION = Set.of("no", "not", "sorry", "actually", "wait", "இல்ல", "இல்லை",
			"illa", "illai");

	/** A customer still has to pay: "₹500 is yet to be given", "இன்னும் ₹400 கொடுக்கல". */
	private static final String OWES = "yet to be (?:given|paid)|yet to (?:give|pay)|not (?:given|paid)"
			+ "|unpaid|pending|balance|\\bdue\\b|remaining|\\bowes?\\b|on credit|kudukala|kodukala|tharala|baaki|\\bbaki\\b|kadan"
			+ "|கொடுக்கல|குடுக்கல|தரல|கொடுக்கவில்லை|தரவில்லை|பாக்கி|கடன்"
			+ "|(?:has|have|needs?) to (?:give|pay)|தர[ணன]ும்|(?:கொடுக்க|குடுக்க)[ணன]ும்|(?:தர|கொடுக்க) ?வேண்டு?"
			+ "|tharanum|k[ou]du?kk?anum";

	private static final Pattern OWED = Pattern.compile(OWES);

	private static final String RUPEES = "(?:\\s*(?:rupees?|rs|bucks|ரூபாய்?|ரூ|rooba\\S*|ruba\\S*)(?![\\p{L}\\p{M}]))?";

	/**
	 * How much is still owed, said right beside the words for it, with or without ₹: "100 pending", "she owes me 100",
	 * "இன்னும் 100 தரல". "Not paid for 3 bags" is no amount, and in "for ₹300 on credit" the 300 is the price.
	 */
	private static final Pattern OWED_AMOUNT = Pattern.compile("(?<![\\d.₹])(?<!\\b(?:for|at) )(?<!\\b(?:for|at) ₹)₹?\\s*"
			+ NUMBER + RUPEES + "(?:\\s+(?:is|are|still|yet|more|she|he|they|இன்னும்|அவ|அவள்|அவங்க|மீதி|innum|ava|avanga))*\\s+(?:"
			+ OWES + ")|(?:" + OWES + ")\\S*(?:\\s+(?:is|of|me|us|still|only|about|இன்னும்|innum))*\\s*₹?\\s*" + NUMBER + RUPEES
			+ "(?=\\s*$|\\s+(?:more|still|only|from|for|to|yet|now|later|tomorrow|next|by|on|தான்|நாளைக்கு|இருக்கு|irukku)(?![\\p{L}\\p{M}]))");

	private static final String SHE = "(?:(?:but|she|he|they|has|already|only|அவ|அவள்|அவங்க|ava|avanga)\\s+)*";

	/** Part of the sale just said, paid already: "she paid 200", "200 paid", "200 கொடுத்தா". Names nobody and nothing else. */
	private static final Pattern PART_PAID = Pattern.compile("^" + SHE + "(?:paid|gave)\\s+(?:me\\s+)?(?:only\\s+)?₹?\\s*" + NUMBER
			+ RUPEES + "(?:\\s+(?:only|now|already))?$|^" + SHE + "₹?\\s*" + NUMBER + RUPEES
			+ "\\s+(?:தான்\\s+)?(?:(?:is\\s+|was\\s+)?paid|கொடுத்தா\\S*|குடுத்தா\\S*|தந்தா\\S*|(?:கொடு|குடு)த்துட்டா\\S*|k[ou]d?uth?aa\\S*|k[ou]d?uth?utt?aa?\\S*|k[ou]duthanga\\S*)$");

	/** Small words left hanging once what is owed has been cut off the end: "… to Devi but she still". */
	private static final Pattern LOOSE_END = Pattern
		.compile("(?:\\s+(?:but|and|with|she|he|they|still|has|have|ஆனா|இன்னும்|அவ|அவள்|அவங்க|மீதி|innum|aana|ava|avanga))+$");

	/** "Sold 3 bags for 250": money, as nothing is counted after it. "For 5 kg" stays a count. */
	private static final Pattern BARE_PRICE = Pattern
		.compile("(?<=\\bfor )(\\d+(?:\\.\\d+)?)(?=\\s*(?:$|[,;!?\\n]|\\.(?!\\d))|\\s+₹?\\d|\\s+(?:and|but|to|each|total|only|with|on credit)\\b)");

	/** "நான் ₹50 தரணும்", "I have to pay": what she owes someone, which isn't a customer's balance. */
	private static final Pattern SHE_OWES = Pattern
		.compile("(?:^|\\s)(?:i|we|நான்|நாங்க|naan) .*(?:to (?:give|pay)|ணும்|னும்|வேண்டு?|anum)");

	/** "From me", said before the customer's name: "என்கிட்ட தேவி 3 பை வாங்கினா". */
	private static final Pattern FROM_ME = Pattern.compile("^(?:என்கிட்ட|எங்கிட்ட|என்னிடம்|enkitta|engitta) ");

	/** Someone else buying is a sale for her: "Lakshmi bought", "அவ வாங்கினா". "வாங்கினேன்" is her buying. */
	private static final Pattern CUSTOMER_BOUGHT = Pattern
		.compile("^(?:(\\p{L}[\\p{L}\\p{M}]*) )?.*?(?:\\b(?:bought|buys|purchased|took)\\b|வாங்கின(?!ேன்|ோம்)\\S*|வாங்கிட்டா\\S*|vaa?ngin(?!en|om)\\S*|vaa?ngitta\\S*)");

	/** A customer paying what she owed: "Lakshmi paid ₹300", "லக்ஷ்மி ₹300 கொடுத்தா". "I paid" is her spending. */
	private static final Pattern PAID = Pattern.compile("\\b(?:paid|gave|returned|settled|cleared)\\b|கொடுத்தா\\S*"
			+ "|குடுத்தா\\S*|தந்தா\\S*|கொடுத்தாங்க|(?:கொடு|குடு)த்துட்டா\\S*|தந்துட்டா\\S*|k[ou]d?uth?utt?aa?\\S*|k[ou]d?uth?aa\\S*|k[ou]duthanga\\S*|thandhaa\\S*");

	/** Something given back: "Lakshmi returned 2 murukku", "லக்ஷ்மி 2 முறுக்கு திருப்பி கொடுத்தா". */
	private static final Pattern GIVEN_BACK = Pattern.compile("\\breturn(?:ed|s)?\\b"
			+ "|\\b(?:brought|gave|sent|took|got)\\b.*\\bback\\b|\\bcame back\\b(?=\\s+from\\b|\\s*$)"
			+ "|\\bthiruppi\\b.*\\b(?:k[ou]d|than|anup)|\\bthirumba k[ou]d"
			+ "|திருப்பி.*(?:கொடு|குடு|தந்|அனுப்)|திரும்ப(?:க்)? (?:கொடு|குடு|தந்)|ரிட்டர்ன்|ரிட்டன்");

	private static final Pattern BACK_FROM = Pattern.compile("\\bfrom (\\p{L}[\\p{L}\\p{M}]*)");

	/** Said right after a return: "I gave her ₹60 back", "60 ரூபாய் கொடுத்தேன்". Names nobody and nothing else. */
	private static final Pattern REFUND = Pattern.compile("^(?:(?:i|we)\\s+)?(?:gave|paid|returned|refunded)\\s+"
			+ "(?:(?:her|him|them|back)\\s+)*₹?\\s*" + NUMBER + RUPEES + "(?:\\s+back)?$"
			+ "|^(?:(?:நான்|naan)\\s+)?₹?\\s*" + NUMBER + RUPEES
			+ "\\s+(?:(?:திருப்பி|திரும்ப|thiruppi)\\s+)?(?:கொடுத்தேன்|குடுத்தேன்|தந்தேன்|k[ou]d?uth?en\\S*)$");

	/** It can't be sold again. */
	private static final Pattern DAMAGED = Pattern.compile("\\b(?:damaged?|broken|spoil[et]d?|spoilt|torn|defective|stale|rotten)\\b"
			+ "|உடைஞ்ச|உடைந்த|கிழிஞ்ச|கிழிந்த|கெட்டு|கெட்ட|சேதம்|டேமேஜ்|பழுது");

	private static final Pattern PAID_OR_SPENT = Pattern
		.compile("\\b(?:paid|pay|spent|spend|kattin\\S*|selav\\S*)\\b|கட்டின|செலவு|செலவழி");

	private static final Pattern PAID_FROM = Pattern
		.compile("\\b(?:received|got)\\b.*?\\bfrom (\\p{L}[\\p{L}\\p{M}]*)");

	private static final Set<String> NOT_A_NAME = Set.of("i", "we", "she", "he", "they", "customer", "someone",
			"today", "நான்", "நாங்க", "அவ", "அவங்க", "அவர்", "இன்னைக்கு", "இன்னிக்கு", "இன்று");

	/** "Sold 3 bags to Devi". */
	private static final Pattern SOLD_TO = Pattern.compile("\\bto (\\p{L}[\\p{L}\\p{M}]*)");

	/** The ending that means "to": "தேவிக்கு", "Devi-க்கு", "தேவிகிட்ட", "devikku". */
	private static final Pattern TO_ENDING = Pattern.compile("-?(?:க்கு|கிட்ட|kitta|k?ku)$");

	/** Said after a name, to show respect: "தேவி அக்காவுக்கு". */
	private static final Set<String> RESPECT = Set.of("அக்கா", "அம்மா", "ஆன்ட்டி", "மேடம்", "அண்ணா", "அண்ணன்", "akka",
			"amma", "aunty", "madam", "anna");

	/** Words with the same ending as "தேவிக்கு" that aren't a customer. */
	private static final Set<String> NOT_SOLD_TO = Set.of("முறுக்கு", "விளக்கு", "சுக்கு", "பாக்கு", "தேக்கு", "சரக்கு",
			"கணக்கு", "என்கிட்ட", "எங்கிட்ட", "enkitta", "engitta", "எனக்கு", "உனக்கு", "நமக்கு", "எங்களுக்கு", "அவளுக்கு", "அவனுக்கு", "அவருக்கு", "அவங்களுக்கு",
			"அவர்களுக்கு", "ஒருத்தருக்கு", "ஒருவருக்கு", "யாருக்கு", "நாளைக்கு", "விலைக்கு", "லாபத்துக்கு", "நஷ்டத்துக்கு",
			"மொத்தத்துக்கு", "வீட்டுக்கு", "கல்யாணத்துக்கு", "பிறந்தநாளுக்கு", "தீபாவளிக்கு", "பொங்கலுக்கு", "murukku",
			"vilakku", "chukku", "enakku", "avalukku", "avangalukku", "avarukku", "naalaikku", "vilaikku");

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

	/** Stands for a day she named without saying which, until the drafts are made. */
	private static final LocalDate SOME_DAY = LocalDate.MIN;

	/** Not a sale or a purchase: "cancelled her order", "will buy 3 bags tomorrow", "threw away 2 bags". */
	private static final Pattern NOT_DONE = Pattern.compile("\\bcancel\\w*|\\bthr(?:ew|own?) (?:away|out)\\b|\\bexchanged?\\b|\\bwill (?:buy|take|order|come)\\b|\\bwants? to (?:buy|order)\\b"
			+ "|கேன்சல்|கான்சல்|ரத்து|வாங்குவா|வாங்கிக்குவா|vaanguva");

	/** What the one who returned something did next: "and took 2 caps", "2 தொப்பி வாங்கினா". */
	private static final Pattern THEN_TOOK = Pattern.compile("^(?:(?:then|also|she|he|they|instead|அவ|அவங்க|பதிலுக்கு)\\s+)*"
			+ "(?:(?:took|bought|purchased)\\b.*|[^a-z]*(?:வாங்கின(?!ேன்|ோம்)|வாங்கிட்டா|எடுத்துக்கிட்டா|எடுத்துட்டு போனா).*)$");

	/** "Returned a bag and took a cap", said in Tamil with one verb after the other. */
	private static final Pattern AFTER_RETURNING = Pattern
		.compile("(?<=(?:திருப்பி|திருப்பிக்) (?:கொடு|குடு)த்து(?:ட்டு)?)\\s+(?=\\S)");

	/** One of something: "a bag", "a baby cap", "another murukku". Not "a few" or "a lot of". */
	private static final Pattern A_FEW = Pattern.compile("^(?:few|lot|bit|couple|dozen|bunch)$");

	private static final Pattern PRICE_FOR_ONE = Pattern.compile("^(?:1|one|ஒரு|ஒன்னு|ஒன்று)\\s");

	@Override
	public List<DraftEntry> parse(String text, List<Product> products) {
		String clean = inDigits(text);
		clean = BARE_PRICE.matcher(clean).replaceAll("₹$1");
		LocalDate today = LocalDate.now(INDIA);
		List<String> clauses = new ArrayList<>();
		List<SpokenDay> days = new ArrayList<>();
		List<Integer> sentences = new ArrayList<>();
		for (String sentence : clean.split("[;!?\\n]+|\\.(?!\\d)")) {
			List<String> parts = clausesIn(sentence);
			clauses.addAll(parts);
			days.addAll(daysIn(sentence, parts, today));
			int number = sentences.isEmpty() ? 0 : sentences.getLast() + 1;
			parts.forEach(part -> sentences.add(number));
		}

		// Fold notes into the line they belong to: corrections, a price for one, and money still owed.
		List<String> kept = new ArrayList<>();
		List<LocalDate> keptDays = new ArrayList<>();
		Map<Integer, String> owedNotes = new java.util.HashMap<>();
		Map<Integer, BigDecimal> partPaid = new java.util.HashMap<>();
		Map<Integer, BigDecimal> refunds = new java.util.HashMap<>();
		Map<Integer, Discount> discounts = new java.util.HashMap<>();
		Map<Integer, Reach> reaches = new java.util.HashMap<>();
		List<Integer> keptSentences = new ArrayList<>();
		boolean correcting = false;
		LocalDate day = null;
		for (int c = 0; c < clauses.size(); c++) {
			String said = clauses.get(c);
			// "Yesterday" holds for what follows, until she names another day.
			SpokenDay named = days.get(c);
			if (named != null) {
				day = named.date() == null ? SOME_DAY : named.date().equals(today) ? null : named.date();
			}
			String clause = SpokenDay.without(said);
			String rest = withoutFiller(clause);
			if (rest.isEmpty()) {
				continue;
			}
			// Taken out here, so that nothing below takes the 10 in "10% discount" for a count or a price.
			Discount discount = Discount.in(clause);
			Reach reach = Reach.BEFORE;
			if (discount != null) {
				String after = Discount.after(clause);
				Product on = findProduct(after, products);
				if (on != null && FIRST_NUMBER.matcher(after).find()) {
					reach = Reach.AFTER;
				}
				else if (on != null) {
					// "3 murukku and 2 bags with 10% discount on the bags": not on the murukku.
					reach = Reach.ONE;
					String before = Discount.without(clause.substring(0, clause.length() - after.length()));
					int at = on.equals(findProduct(before, products)) ? -1 : lastWith(on, kept, products);
					if (at >= 0) {
						discounts.put(at, discount);
						reaches.put(at, reach);
						discount = null;
					}
					clause = at >= 0 || findProduct(before, products) != null ? before : Discount.without(clause);
				}
				clause = Discount.without(clause);
				rest = withoutFiller(clause);
				if (typesIn(clause).isEmpty() && !FIRST_NUMBER.matcher(clause).find()
						&& findProduct(clause, products) == null) {
					// Said on its own: for what was sold before it, or else after it.
					if (discount != null) {
						discounts.put(Math.max(0, kept.size() - 1), discount);
						reaches.put(Math.max(0, kept.size() - 1), kept.isEmpty() ? Reach.AFTER : Reach.BEFORE);
					}
					continue;
				}
			}
			Matcher part = PART_PAID.matcher(clause);
			if (!kept.isEmpty() && part.find() && typesIn(kept.getLast()).contains(EntryType.SALE)) {
				partPaid.put(kept.size() - 1, new BigDecimal(amountOf(part)));
				continue;
			}
			Matcher refund = REFUND.matcher(clause);
			if (!kept.isEmpty() && isReturn(kept.getLast(), products) && refund.find()) {
				refunds.put(kept.size() - 1, new BigDecimal(amountOf(refund)));
				continue;
			}
			boolean hasVerb = !typesIn(clause).isEmpty();
			if (OWED.matcher(clause).find() && !SHE_OWES.matcher(clause).find() && !kept.isEmpty()
					&& !CUSTOMER_BOUGHT.matcher(clause).find()) {
				// "Not paid" has a verb in it, but says nothing new was bought.
				List<EntryType> others = typesIn(OWED.matcher(clause).replaceAll(" "));
				if (others.isEmpty() || others.equals(List.of(EntryType.SALE))) {
					owedNotes.put(kept.size() - 1, clause);
					continue;
				}
			}
			String afterCorrection = withoutCorrection(rest);
			if (afterCorrection.length() < rest.length()) {
				correcting = true;
				rest = afterCorrection;
				if (rest.isEmpty()) {
					continue;
				}
			}
			if (correcting && !kept.isEmpty() && FIRST_NUMBER.matcher(rest).find()) {
				kept.set(kept.size() - 1, correct(kept.getLast(), rest));
				correcting = false;
				if (discount != null) {
					discounts.put(kept.size() - 1, discount);
					reaches.put(kept.size() - 1, reach);
				}
				if (named != null) {
					keptDays.set(keptDays.size() - 1, day);
				}
				continue;
			}
			correcting = false;
			Matcher amount = AMOUNT.matcher(clause);
			if (!hasVerb && !kept.isEmpty() && amount.find()
					&& (EACH.matcher(clause).find() || PRICE_FOR_ONE.matcher(rest).find())) {
				kept.set(kept.size() - 1, kept.getLast() + " each ₹" + amountOf(amount));
				continue;
			}
			// "Devi returned a bag and took 2 caps": Devi took them.
			if (!kept.isEmpty() && isReturn(kept.getLast(), products) && THEN_TOOK.matcher(clause).matches()
					&& findProduct(clause, products) != null) {
				String by = returnedBy(kept.getLast(), products);
				clause = by == null ? clause
						: by.toLowerCase(Locale.ROOT) + " " + clause.replaceFirst("^(?:(?:then|also|she|he|they|instead|அவ|அவங்க|பதிலுக்கு)\\s+)+", "");
			}
			kept.add(clause);
			keptDays.add(day);
			keptSentences.add(sentences.get(c));
			if (discount != null) {
				discounts.put(kept.size() - 1, discount);
				reaches.put(kept.size() - 1, reach);
			}
		}

		List<EntryType> types = fillMissingTypes(
				kept.stream().map(clause -> isReturn(clause, products) ? EntryType.RETURN : findType(clause)).toList(),
				TAMIL.matcher(clean).find());
		nameTheSameProduct(kept, types, products);
		Map.copyOf(discounts).forEach((i, discount) -> {
			if (discount.everyone()) {
				List<Integer> sales = java.util.stream.IntStream.range(0, kept.size())
					.filter(other -> types.get(other) == EntryType.SALE && !NOT_DONE.matcher(kept.get(other)).find())
					.boxed()
					.toList();
				// ₹50 off for both customers is ₹50 each, but ₹50 off one customer's whole sale comes off once.
				if (discount.canBeShared() || sales.stream()
					.map(kept::get)
					.map(clause -> customerIn(clause) != null ? customerIn(clause) : soldTo(clause, products))
					.filter(java.util.Objects::nonNull)
					.distinct()
					.count() > 1) {
					sales.forEach(sale -> discounts.putIfAbsent(sale, discount));
				}
				return;
			}
			List<Integer> sold = i < kept.size() && discount.canBeShared()
					? soldWith(i, reaches.get(i), kept, types, keptSentences, TAMIL.matcher(kept.get(i)).find()) : List.of();
			long customers = Stream.concat(Stream.of(i), sold.stream())
				.map(kept::get)
				.map(clause -> customerIn(clause) != null ? customerIn(clause) : soldTo(clause, products))
				.filter(java.util.Objects::nonNull)
				.distinct()
				.count();
			// "3 to Devi and 2 to Priya with 10% discount" is Priya's.
			if (customers < 2 && sold.stream().noneMatch(discounts::containsKey)) {
				sold.forEach(other -> discounts.put(other, discount));
			}
		});
		String returnedBy = null;
		List<DraftEntry> drafts = new ArrayList<>();
		for (int i = 0; i < kept.size(); i++) {
			String clause = kept.get(i);
			LocalDate date = keptDays.get(i);
			// She is asked what happened, as nothing has yet.
			if (NOT_DONE.matcher(clause).find()) {
				drafts.add(read(clause, null, products, null, date));
				continue;
			}
			if (types.get(i) == EntryType.RETURN) {
				// "Lakshmi returned 2 murukku and 3 adhirasam": both came from her.
				String by = returnedBy(clause, products);
				returnedBy = by == null ? returnedBy : by;
				DraftEntry back = read(clause, EntryType.RETURN, products, returnedBy, date);
				drafts.add(refunds.containsKey(i) ? back.returned(returnedBy, refunds.get(i)) : back);
				continue;
			}
			String customer = customerIn(clause);
			if (customer == null && types.get(i) == EntryType.SALE) {
				customer = soldTo(clause, products);
			}
			if (types.get(i) == EntryType.PAYMENT) {
				// "Lakshmi paid ₹300 for 2 bags" is a sale she was paid for in full.
				EntryType type = findProduct(clause, products) != null ? EntryType.SALE : EntryType.PAYMENT;
				drafts.add(read(clause, type, products, payerIn(clause), date));
				continue;
			}
			// "2 சுடிதார் தச்சு ₹1200-க்கு வித்துட்டேன்": she made them and sold them.
			if (typesIn(clause).containsAll(List.of(EntryType.MADE, EntryType.SALE))) {
				DraftEntry sold = discounted(read(clause, EntryType.SALE, products, customer, date), discounts.get(i),
						products);
				drafts.add(read(clause, EntryType.MADE, products, null, date));
				drafts.add(withOwed(sold, owedNotes.get(i), partPaid.get(i)));
			}
			else {
				// "Devi bought 2 murukku but hasn't paid" is the sale and the note in one.
				String note = owedNotes.getOrDefault(i, OWED.matcher(clause).find() ? clause : null);
				DraftEntry draft = discounted(read(clause, types.get(i), products, customer, date), discounts.get(i),
						products);
				drafts.add(withOwed(draft, note, partPaid.get(i)));
			}
		}
		return drafts.stream()
			.map(draft -> SOME_DAY.equals(draft.entryDate()) ? draft.on(null, true) : draft)
			.toList();
	}

	private static String inDigits(String text) {
		return Discount.inPlainWords(
				NumberWords.toDigits(normalise(text).replaceAll("(?<!\\p{L})(?:rs\\.?|inr)\\s*(?=\\d)", "₹")
					.replaceAll("(?<=\\d),(?=\\d)", "")));
	}

	private static List<String> clausesIn(String sentence) {
		return Arrays.stream(sentence.split(",+|\\s(?:and|மற்றும்)\\s"))
			.map(String::strip)
			.filter(clause -> !clause.isEmpty())
			.flatMap(AFTER_RETURNING::splitAsStream)
			.flatMap(RuleBasedEntryParser::splitOffOwed)
			.toList();
	}

	/** The day named in each part. "Sold 2 bags and 3 caps yesterday" was all yesterday, when no other day is named. */
	private static List<SpokenDay> daysIn(String sentence, List<String> parts, LocalDate today) {
		List<SpokenDay> days = new ArrayList<>(parts.stream().map(part -> SpokenDay.in(part, today)).toList());
		List<Integer> dated = java.util.stream.IntStream.range(0, parts.size()).filter(i -> days.get(i) != null).boxed().toList();
		if (dated.size() != 1) {
			return days;
		}
		int at = dated.getFirst();
		String part = parts.get(at);
		String undated = SpokenDay.without(part);
		boolean joined = Pattern.compile("\\s(?:and|மற்றும்)\\s+" + Pattern.quote(part)).matcher(sentence).find();
		if (joined && !undated.isEmpty() && part.startsWith(undated) && !PART_PAID.matcher(undated).find()) {
			java.util.Collections.fill(days.subList(0, at), days.get(at));
		}
		return days;
	}

	/**
	 * Whether any part of what she said is something the model has no kind for: a return, nothing done yet, or a
	 * discount, which it would leave out of the amount.
	 */
	static boolean isBeyondTheModel(String text, List<Product> products) {
		if (Discount.in(inDigits(text)) != null) {
			return true;
		}
		return Arrays.stream(normalise(text).split("[,;!?\\n]+|\\.(?!\\d)|\\s(?:and|மற்றும்)\\s"))
			.flatMap(AFTER_RETURNING::splitAsStream)
			.anyMatch(clause -> isReturn(clause, products) || NOT_DONE.matcher(clause).find());
	}

	/**
	 * One of her products came back. "Lakshmi returned 300" names no product, so it is money, and so is "returned ₹300
	 * for 2 bags". "Returned 2 bags for ₹300" is the bags.
	 */
	private static boolean isReturn(String clause, List<Product> products) {
		if (!GIVEN_BACK.matcher(clause).find() || findProduct(clause, products) == null) {
			return false;
		}
		Matcher amount = AMOUNT.matcher(clause);
		return !amount.find() || clause.substring(0, amount.start()).matches(".*\\b(?:for|worth|at)\\s*");
	}

	/** Who brought it back: "Lakshmi returned 2 murukku", "got 2 murukku back from Lakshmi". Null when she didn't say. */
	private static String returnedBy(String clause, List<Product> products) {
		Matcher from = BACK_FROM.matcher(clause);
		if (from.find() && isName(from.group(1)) && !isProductWord(from.group(1), products)) {
			return capitalise(from.group(1));
		}
		Matcher back = GIVEN_BACK.matcher(clause);
		String before = back.find() ? clause.substring(0, back.start()) : clause;
		return Arrays.stream(before.strip().split("\\s+"))
			.filter(word -> !FILLER.contains(word))
			.findFirst()
			.filter(word -> isName(word) && !isProductWord(word, products) && !DAMAGED.matcher(word).find())
			.map(RuleBasedEntryParser::capitalise)
			.orElse(null);
	}

	/** "Sold 3 bags for 300 to Devi 100 pending" is the sale, then what is owed for it. */
	private static Stream<String> splitOffOwed(String clause) {
		Matcher owed = OWED_AMOUNT.matcher(clause);
		if (SHE_OWES.matcher(clause).find() || !owed.find() || owed.start() == 0) {
			return Stream.of(clause);
		}
		String sale = LOOSE_END.matcher(clause.substring(0, owed.start()).stripTrailing()).replaceFirst("");
		// Without a sale before it, "Devi still owes 100" is one thought.
		return typesIn(sale).contains(EntryType.SALE) ? Stream.of(sale, clause.substring(owed.start()).strip())
				: Stream.of(clause);
	}

	private DraftEntry read(String clause, EntryType type, List<Product> products, String customer, LocalDate date) {
		if (type == EntryType.PAYMENT) {
			Matcher money = AMOUNT.matcher(clause);
			Matcher number = FIRST_NUMBER.matcher(clause);
			BigDecimal paid = money.find() ? new BigDecimal(amountOf(money))
					: number.find() ? new BigDecimal(number.group(1)) : null;
			return new DraftEntry(type, null, customer, null, null, paid, customer, null, date,
					findProblems(type, null, customer, null, paid, customer));
		}
		BigDecimal amount = null;
		Matcher amountMatch = AMOUNT.matcher(clause);
		String rest = clause;
		if (amountMatch.find()) {
			amount = new BigDecimal(amountOf(amountMatch));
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
		Set<String> customerWords = customer == null ? Set.of()
				: Set.of(customer.toLowerCase(Locale.ROOT).split(" "));
		List<String> itemWords = new ArrayList<>();
		for (String word : rest.strip().split("\\s+")) {
			if (UNITS.containsKey(word)) {
				unit = UNITS.get(word);
				continue;
			}
			if (word.isEmpty() || FILLER.contains(word) || customerWords.contains(word)
					|| customerWords.contains(withoutTo(word)) || findType(word) != null
					|| OWED.matcher(word).find()) {
				continue;
			}
			// Tamil adds "க்கு" for "for": "₹300-க்கு", "கொலுசுக்கு".
			String bare = word.replaceAll("-?க்கு$", "").replaceAll("^-|-$", "");
			if (!bare.isEmpty() && !FILLER.contains(bare)) {
				itemWords.add(bare);
			}
		}
		String itemName = String.join(" ", itemWords);

		// A purchase is an ingredient or a bill, even when its name contains a product's name.
		Product product = type == EntryType.PURCHASE ? null : findProduct(clause, products);
		if (product != null) {
			itemName = product.getName();
			if (quantity == null && saysOne(clause, product)) {
				quantity = BigDecimal.ONE;
			}
			if (type == EntryType.SALE && amount == null && quantity != null) {
				amount = product.getPrice().multiply(quantity);
			}
			// "3 key chains for ₹50" when one costs ₹80: too little for all three, so it is the price of each.
			else if (type == EntryType.SALE && !each && amount != null && quantity != null
					&& quantity.compareTo(BigDecimal.ONE) > 0 && amount.compareTo(product.getPrice()) <= 0
					&& !TOTAL.matcher(clause).find() && !PAID.matcher(clause).find() && !OWED.matcher(clause).find()) {
				amount = amount.multiply(quantity);
			}
		}
		if (type == EntryType.MADE) {
			amount = null;
		}
		// "Paid 200 for gas": a lone number she paid or spent is money, not a count.
		if (type == EntryType.PURCHASE && amount == null && quantity != null && unit == null
				&& PAID_OR_SPENT.matcher(clause).find()) {
			amount = quantity;
			quantity = null;
		}
		return new DraftEntry(type, product == null ? null : product.getId(), itemName, quantity, unit, amount,
				type == EntryType.SALE || type == EntryType.RETURN ? customer : null, null, date,
				findProblems(type, product, itemName, quantity, amount, customer),
				type == EntryType.RETURN ? !DAMAGED.matcher(clause).find() : null, false, null);
	}

	/** "A bag", "an old key chain": one of them. "A few bags" and "a box" are not. */
	private static boolean saysOne(String clause, Product product) {
		String[] words = clause.split("\\s+");
		String[] name = normalise(product.getName()).split("\\s+");
		for (int i = 0; i < words.length; i++) {
			if (!Set.of("a", "an", "another").contains(words[i])) {
				continue;
			}
			for (int j = i + 1; j < Math.min(words.length, i + 5) && !A_FEW.matcher(words[j]).matches(); j++) {
				if (words[j].equals(name[name.length - 1])) {
					return true;
				}
			}
		}
		return false;
	}

	/** "Sold 3 murukku to Devi and 2 to Priya": the 2 are murukku as well. Only for a count and a customer, nothing else. */
	private void nameTheSameProduct(List<String> kept, List<EntryType> types, List<Product> products) {
		for (int i = 0; i < kept.size(); i++) {
			String clause = kept.get(i);
			String customer = types.get(i) != EntryType.SALE || NOT_DONE.matcher(clause).find() ? null
					: customerIn(clause) != null ? customerIn(clause) : soldTo(clause, products);
			if (customer == null || findProduct(clause, products) != null) {
				continue;
			}
			DraftEntry alone = read(clause, EntryType.SALE, products, customer, null);
			if (alone.quantity() == null || !Set.of("", "more", "another").contains(alone.itemName())) {
				continue;
			}
			// Tamil can say it last: "தேவிக்கு 3, பிரியாவுக்கு 2 முறுக்கு வித்தேன்".
			int other = i > 0 ? i - 1 : 1;
			if (other < kept.size() && !NOT_DONE.matcher(kept.get(other)).find()
					&& (types.get(other) == EntryType.SALE || types.get(other) == EntryType.MADE)) {
				Product same = findProduct(kept.get(other), products);
				if (same != null) {
					kept.set(i, clause + " " + normalise(same.getName()));
				}
			}
		}
	}

	/** Which other things a discount may be for: those said before it, those said after it, or only the one it is said of. */
	private enum Reach {

		BEFORE, AFTER, ONE

	}

	private static int lastWith(Product product, List<String> kept, List<Product> products) {
		for (int i = kept.size() - 1; i >= 0; i--) {
			if (product.equals(findProduct(kept.get(i), products))) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * The other things in the same sale, for a discount on all of it: "sold 3 murukku and 2 bags with 10% discount".
	 * They share one verb, so "sold 3 murukku and sold 2 bags with 10% discount" is only the bags.
	 */
	private List<Integer> soldWith(int at, Reach reach, List<String> kept, List<EntryType> types, List<Integer> sentences,
			boolean tamil) {
		int step = reach == Reach.BEFORE ? -1 : 1;
		boolean first = at == 0 || !sentences.get(at - 1).equals(sentences.get(at));
		boolean verb = findType(kept.get(at)) != null;
		if (reach == Reach.ONE || reach == Reach.AFTER && !first || types.get(at) != EntryType.SALE) {
			return List.of();
		}
		List<Integer> found = new ArrayList<>();
		for (int i = at + step; i >= 0 && i < kept.size() && sentences.get(i).equals(sentences.get(at))
				&& types.get(i) == EntryType.SALE && !NOT_DONE.matcher(kept.get(i)).find(); i += step) {
			if (findType(kept.get(i)) != null) {
				if (!verb) {
					found.add(i);
				}
				// "Sold 4 caps, 3 murukku, sold 2 bags with 10% off": in English the murukku go with the caps.
				return verb && step < 0 && !tamil ? List.of() : found;
			}
			found.add(i);
		}
		return found;
	}

	/** Takes a discount off the usual price. A different price that she said is what she got, so it stays. */
	private static DraftEntry discounted(DraftEntry draft, Discount discount, List<Product> products) {
		if (discount == null || draft.type() != EntryType.SALE ) {
			return draft;
		}
		if (draft.productId() == null || draft.quantity() == null) {
			// Taken off once she picks the product or the count.
			return draft.amount() == null ? withDiscount(draft, null, draft.problems(), discount) : draft;
		}
		BigDecimal usual = products.stream()
			.filter(product -> draft.productId().equals(product.getId()))
			.findFirst()
			.orElseThrow()
			.getPrice()
			.multiply(draft.quantity());
		if (draft.amount() == null || draft.amount().compareTo(usual) != 0) {
			return draft;
		}
		BigDecimal amount = discount.off(usual, draft.quantity());
		List<Problem> problems = new ArrayList<>(draft.problems());
		if (amount == null) {
			problems.add(Problem.MISSING_AMOUNT);
		}
		return withDiscount(draft, amount, problems, discount);
	}

	private static DraftEntry withDiscount(DraftEntry draft, BigDecimal amount, List<Problem> problems, Discount discount) {
		return new DraftEntry(draft.type(), draft.productId(), draft.itemName(), draft.quantity(), draft.unit(), amount,
				draft.customer(), draft.owed(), draft.entryDate(), problems, draft.restocked(), draft.ai(), discount);
	}

	/** Adds what the customer still owes. Without an amount, she owes all she hasn't paid. */
	private static DraftEntry withOwed(DraftEntry draft, String note, BigDecimal paid) {
		if (note == null && paid == null || draft.type() != EntryType.SALE) {
			return draft;
		}
		BigDecimal owed = note == null ? null : owedIn(note);
		BigDecimal amount = draft.amount();
		if (amount == null && owed != null) {
			amount = paid == null ? owed : owed.add(paid);
		}
		if (owed == null && amount != null) {
			owed = paid == null ? amount : amount.subtract(paid);
			// Paid in full, or more than this sale: nothing is left to pay.
			owed = owed.signum() > 0 ? owed : null;
		}
		if (owed != null && amount != null && owed.compareTo(amount) > 0) {
			owed = amount;
		}
		List<Problem> problems = new ArrayList<>(draft.problems());
		if (amount != null) {
			problems.remove(Problem.MISSING_AMOUNT);
		}
		return new DraftEntry(draft.type(), draft.productId(), draft.itemName(), draft.quantity(), draft.unit(), amount,
				draft.customer(), owed, draft.entryDate(), problems, draft.restocked(), draft.ai(), draft.discount());
	}

	private static BigDecimal owedIn(String note) {
		Matcher beside = OWED_AMOUNT.matcher(note);
		if (beside.find()) {
			return new BigDecimal(amountOf(beside));
		}
		Matcher anywhere = AMOUNT.matcher(note);
		return anywhere.find() ? new BigDecimal(amountOf(anywhere)) : null;
	}

	/** Puts the corrected number (and amount, if she gave one) into the line she corrected. */
	private static String correct(String original, String correction) {
		Matcher newAmount = AMOUNT.matcher(correction);
		String corrected = original;
		String newQuantityText = correction;
		if (newAmount.find()) {
			Matcher oldAmount = AMOUNT.matcher(original);
			corrected = oldAmount.find() ? oldAmount.replaceFirst("₹" + amountOf(newAmount))
					: corrected + " ₹" + amountOf(newAmount);
			newQuantityText = newAmount.replaceFirst(" ");
		}
		Matcher newQuantity = FIRST_NUMBER.matcher(newQuantityText);
		if (!newQuantity.find()) {
			return corrected;
		}
		// Replace the first number that isn't the amount.
		Matcher amountInOriginal = AMOUNT.matcher(corrected);
		int amountStart = amountInOriginal.find() ? amountInOriginal.start() : -1;
		int amountEnd = amountStart < 0 ? -1 : amountInOriginal.end();
		Matcher number = FIRST_NUMBER.matcher(corrected);
		while (number.find()) {
			if (number.start() >= amountStart && number.start() < amountEnd) {
				continue;
			}
			return corrected.substring(0, number.start()) + newQuantity.group(1) + corrected.substring(number.end());
		}
		return corrected;
	}

	private static String amountOf(Matcher amount) {
		return amount.group(1) != null ? amount.group(1) : amount.group(2);
	}

	private static String withoutFiller(String clause) {
		return Arrays.stream(clause.split("\\s+")).filter(word -> !FILLER.contains(word)).collect(
				java.util.stream.Collectors.joining(" "));
	}

	private static String withoutCorrection(String text) {
		String[] words = text.split("\\s+");
		int i = 0;
		while (i < words.length && CORRECTION.contains(words[i])) {
			i++;
		}
		return String.join(" ", Arrays.copyOfRange(words, i, words.length));
	}

	/** The name before "bought" or "வாங்கினா", when someone else bought from her. */
	private static String customerIn(String clause) {
		Matcher match = CUSTOMER_BOUGHT.matcher(FROM_ME.matcher(clause).replaceFirst(""));
		if (!match.find() || match.group(1) == null) {
			return null;
		}
		String name = match.group(1);
		if (NOT_A_NAME.contains(name) || FILLER.contains(name) || UNITS.containsKey(name) || findTypeOf(name) != null) {
			return null;
		}
		return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
	}

	/** Who she sold to: "தேவிக்கு 3 பை வித்தேன்", "sold 3 bags to Devi". Null when she didn't say. */
	private static String soldTo(String clause, List<Product> products) {
		Matcher english = SOLD_TO.matcher(clause);
		if (english.find() && isName(english.group(1)) && !isProductWord(english.group(1), products)) {
			return capitalise(english.group(1));
		}
		String[] words = clause.split("\\s+");
		for (int i = 0; i < words.length; i++) {
			String word = words[i];
			String name = withoutTo(word);
			// "தேவி கிட்ட" has the ending as its own word.
			int at = name.isEmpty() && i > 0 ? i - 1 : i;
			if (at < i) {
				name = words[at];
			}
			boolean counted = at > 0 && words[at - 1].matches(".*\\d");
			if (name.equals(word) || name.length() < 2 || counted || NOT_SOLD_TO.contains(word) || !isName(name)
					|| name.startsWith("ரூபா") || name.startsWith("rup") || name.startsWith("roob")
					|| isProductWord(word, products) || isProductWord(name, products)) {
				continue;
			}
			if (RESPECT.contains(name) && at > 0 && isName(words[at - 1]) && !isProductWord(words[at - 1], products)) {
				return capitalise(words[at - 1]) + " " + name;
			}
			return capitalise(name);
		}
		return null;
	}

	/** "தேவிக்கு" to "தேவி". Also undoes the sound Tamil adds in between: "பிரியாவுக்கு", "குமாருக்கு", "செல்வத்துக்கு". */
	private static String withoutTo(String word) {
		String name = TO_ENDING.matcher(word).replaceFirst("");
		if (name.equals(word)) {
			return word;
		}
		return name.replaceAll("(?<=[ாேோைa-z])வு$|(?<=a)vu$", "")
			.replaceAll("(?<=[ரஷஸ])ு$|(?<=[க-ஹ]ன)ு$", "்")
			.replaceAll("(?<!மு)த்து$", "ம்")
			.replaceAll("(?<=[rnsh])u$", "");
	}

	private static boolean isProductWord(String word, List<Product> products) {
		return products.stream()
			.flatMap(product -> Stream.of(product.getName(), product.getTamilName()))
			.filter(name -> name != null)
			.flatMap(name -> Arrays.stream(normalise(name).split("\\s+")))
			.anyMatch(word::equals);
	}

	static List<Problem> findProblems(EntryType type, Product product, String itemName, BigDecimal quantity,
			BigDecimal amount, String customer) {
		List<Problem> problems = new ArrayList<>();
		if (type == EntryType.PAYMENT) {
			if (customer == null || customer.isBlank()) {
				problems.add(Problem.MISSING_CUSTOMER);
			}
			if (amount == null) {
				problems.add(Problem.MISSING_AMOUNT);
			}
			return problems;
		}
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
		List<EntryType> types = typesIn(clause);
		return types.isEmpty() ? null : types.getFirst();
	}

	private static EntryType findTypeOf(String word) {
		List<EntryType> types = typesIn(word);
		return types.isEmpty() ? null : types.getFirst();
	}

	/** Every kind of entry the clause mentions, in a fixed order. Someone else buying counts as a sale. */
	private static List<EntryType> typesIn(String clause) {
		if (payerIn(clause) != null) {
			return List.of(EntryType.PAYMENT);
		}
		boolean customerBought = CUSTOMER_BOUGHT.matcher(clause).find() && !clause.matches("^(?:i|we|நான்|நாங்க)\\b.*")
				&& !firstPersonBuying(clause);
		List<EntryType> found = new ArrayList<>();
		for (EntryType type : List.of(EntryType.SALE, EntryType.PURCHASE, EntryType.MADE)) {
			boolean mentioned = Arrays.stream(clause.split("\\s+"))
				.anyMatch(word -> VERB_STARTS.get(type).stream().anyMatch(word::startsWith));
			if (type == EntryType.SALE && customerBought) {
				mentioned = true;
			}
			if (type == EntryType.PURCHASE && customerBought) {
				mentioned = false;
			}
			if (mentioned) {
				found.add(type);
			}
		}
		return found;
	}

	/** Who paid her, for "Lakshmi paid ₹300" or "received ₹300 from Lakshmi"; null when she paid. */
	private static String payerIn(String clause) {
		Matcher from = PAID_FROM.matcher(clause);
		if (from.find() && isName(from.group(1))) {
			return capitalise(from.group(1));
		}
		Matcher paid = PAID.matcher(clause);
		if (!paid.find()) {
			return null;
		}
		String[] words = clause.substring(0, paid.start()).strip().split("\\s+");
		String name = Arrays.stream(words).filter(word -> !FILLER.contains(word)).findFirst().orElse(null);
		boolean english = paid.group().matches("paid|gave|returned|settled|cleared");
		// English puts the payer right before the verb: "lakshmi paid", not "paid 200 for gas".
		if (name == null || !isName(name) || english && !words[words.length - 1].equals(name)) {
			return null;
		}
		return capitalise(name);
	}

	private static boolean isName(String word) {
		return word.matches("[\\p{L}\\p{M}]+") && !NOT_A_NAME.contains(word) && !FILLER.contains(word)
				&& !UNITS.containsKey(word) && !CORRECTION.contains(word)
				&& VERB_STARTS.values().stream().flatMap(List::stream).noneMatch(word::startsWith);
	}

	private static String capitalise(String name) {
		return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
	}

	/** "Bought 5 kg flour" with no one named: she bought it. */
	private static boolean firstPersonBuying(String clause) {
		Matcher match = CUSTOMER_BOUGHT.matcher(clause);
		if (!match.find()) {
			return false;
		}
		String first = match.group(1);
		boolean english = clause.matches(".*\\b(?:bought|buys|purchased|took)\\b.*");
		if (english) {
			// The subject must come right before the verb: "lakshmi bought", not "bought 5 kg".
			return first == null || !clause.matches("^\\S+ (?:bought|buys|purchased|took)\\b.*")
					|| NOT_A_NAME.contains(first) && !Set.of("she", "he", "they", "customer", "someone").contains(first);
		}
		return false;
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

	/** The product named anywhere in what she said, or null. */
	public static Product productIn(String said, List<Product> products) {
		return findProduct(normalise(said).replaceAll("[?!.,]", " "), products);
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
			.orElseGet(() -> findByOneWord(clause, products));
	}

	/** "5 bags" means "Crochet bag" when no other product has the word "bag". "crochet chain" stays unknown. */
	private static Product findByOneWord(String clause, List<Product> products) {
		Set<Product> found = new java.util.LinkedHashSet<>();
		for (String word : clause.split("\\s+")) {
			String single = word.replaceAll("-?க்கு$", "").replaceAll("(?<=\\p{L}{3})e?s$", "")
				// "பைய", "தொப்பியை": the same word, as the thing something was done to.
				.replaceAll("(?<=[ைி])யை?$", "");
			// Whole Tamil words can be two letters long: "பை" is a bag.
			if (single.length() < (TAMIL.matcher(single).find() ? 2 : 3) || FILLER.contains(single) || UNITS.containsKey(single)) {
				continue;
			}
			for (Product product : products) {
				boolean has = Stream.of(product.getName(), product.getTamilName())
					.filter(name -> name != null && !name.isBlank())
					.flatMap(name -> Arrays.stream(normalise(name).split("\\s+")))
					.anyMatch(single::equals);
				if (has) {
					found.add(product);
				}
			}
		}
		return found.size() == 1 ? found.iterator().next() : null;
	}

	static String normalise(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFC)
			.toLowerCase(Locale.ROOT)
			.replaceAll("(?<=\\d)(?=\\p{L})", " ")
			.replaceAll("[ \\t]+", " ")
			.strip();
	}

}
