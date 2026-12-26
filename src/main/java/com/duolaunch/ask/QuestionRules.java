package com.duolaunch.ask;

import com.duolaunch.entry.RuleBasedEntryParser;
import com.duolaunch.product.Product;
import java.text.Normalizer;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Understands the usual questions from the words in them, so they cost nothing and work without the internet. */
final class QuestionRules {

	/** @param sure false when it is a guess, worth checking with the language model */
	record Guess(Question question, boolean sure) {
	}

	private static final Map<Topic, Pattern> WORDS = new LinkedHashMap<>();

	/** Topics that win over others named with them: "which scheme gives a loan" is about schemes. */
	private static final Map<Topic, Set<Topic>> WINS_OVER = Map.of(
			Topic.OWED, EnumSet.of(Topic.MESSAGE, Topic.SALES),
			Topic.SCHEMES, EnumSet.of(Topic.LOAN, Topic.HELP),
			Topic.LOW_STOCK, EnumSet.of(Topic.STOCK),
			Topic.MESSAGE, EnumSet.of(Topic.PRICE, Topic.HELP),
			Topic.BEST_SELLER, EnumSet.of(Topic.SALES),
			Topic.PROFIT, EnumSet.of(Topic.SALES),
			Topic.LEFT_OVER, EnumSet.of(Topic.SALES, Topic.SPENDING));

	static {
		words(Topic.OWED, "\\bowes?\\b|\\bowed\\b|\\bowing\\b|(?:to|yet to) collect|(?:not|hasn't|haven't) paid|\\bpending\\b|பாக்கி|baa?kk?i"
				+ "|தரணும்|தரனும்|தர ?வேண்டு|தரல|கொடுக்கல|குடுக்கல|tharanum|tharala|k[ou]du?kk?ala");
		words(Topic.SCHEMES, "\\bschemes?\\b|subsid|\\bgovernment\\b|\\bgovt\\b|mudra|முத்ரா|\\bkkt\\b|twees|திட்டம்|திட்டங்கள்|மானியம்|அரசு|அரசாங்க|thittam|maaniyam|arasu");
		words(Topic.LOAN, "\\bloans?\\b|\\bbank\\b|லோன்|வங்கி|பேங்க்|vangi");
		words(Topic.MESSAGE, "\\b(?:write|draft|make|send|create)\\b.*\\b(?:message|offer|wish(?:es)?|greetings?|ad|advert\\w*|poster|post)\\b"
				+ "|\\b(?:offer|greeting|festival|whatsapp) message|(?:மெசேஜ்|செய்தி|வாழ்த்து|விளம்பரம்).*(?:எழுது|எழுதி|வேண்டும்|வேணும்|அனுப்ப|தயார்|செஞ்சு|போட)"
				+ "|(?:message|vaazhthu|vaalthu).*(?:ezhud|eludh|ezhuth|eluth|venum|anupp)");
		words(Topic.LOW_STOCK, "(?:running|run|runs|ran) (?:low|out)|(?:stock|ஸ்டாக்|கையிருப்பு).*(?:\\blow\\b|குறைவா|குறைந்த|கம்மி|kammi|தீர)|\\blow (?:on|in) |\\blow stock|தீர்ந்து|தீரப்|தீர போ|theernth|theera ?po|\\brestock");
		words(Topic.STOCK, "\\bstock\\b|\\binventory\\b|ஸ்டாக்|கையிருப்பு");
		words(Topic.PRICE, "\\bpric(?:e|es|ing)\\b|\\bdiscount\\b|\\bbargain|\\btoo (?:cheap|costly|expensive)|(?:should|can) i charge|விலை(?!க்கு)|ரேட்|தள்ளுபடி|பேரம்|\\bvilai\\b");
		words(Topic.MAKE_MORE, "(?:what|which)\\b.*\\b(?:should|can|to|do) (?:i )?(?:make|stitch|cook|prepare|produce)|(?:make|produce) more of"
				+ "|(?:எதை|எது|என்ன|எந்த|edha|edhai|enna|entha).*(?:செய்யலாம்|செய்யணும்|செய்ய ?வேண்டு|பண்ணலாம்|பண்ணணும்|தைக்கலாம்|பின்னலாம்|seiyalaam|seyyalam|seiyalam|pannalam|pannalaam)");
		words(Topic.BEST_SELLER, "best[- ]?sell|sell(?:s|ing)? (?:the )?(?:most|best|well|fast)|\\bmost (?:sold|popular)|sold (?:the )?most|(?:not|isn't|doesn't) sell(?:ing)?|(?:அதிகமா|அதிகம்|நல்லா|ரொம்ப)\\S*.*(?:விற்ப|விக்க|விக்கு|விற்ற|வித்த|விற்கு|விற்று|விற்பனை|போகுது)|(?:nalla|adhigam|athigam)\\S*.*(?:vikku|vikk|vith|pogud)");
		words(Topic.LEFT_OVER, "left ?over|(?:money|cash|much).*\\b(?:left|remaining)\\b|மீதி|மிச்சம்|மிஞ்ச|micham|meedhi|meethi");
		words(Topic.PROFIT, "\\bprofits?\\b|\\bloss(?:es)?\\b|did i earn|லாபம்|லாபமா|லாபத்|இலாபம்|நஷ்டம்|நஷ்டமா|l[ao]+bam|nashtam|nastam");
		words(Topic.SPENDING, "\\bspen[dt]\\b|\\bspending\\b|\\bexpenses?\\b|செலவு|செலவா|செலவழி|செலவாகி|selav");
		words(Topic.SALES, "\\bsales?\\b|\\bsold\\b|did i sell|விற்பனை|வித்தேன்|வித்திருக்க|விற்றேன்|விற்றிருக்க|வியாபாரம்|vithen|viththen|vithiruk|vitten|virpanai|viyabaram|viyaparam");
		words(Topic.HELP, "^(?:hi|hello|hey|vanakkam|வணக்கம்|help|உதவி|ஹலோ)(?![\\p{L}\\p{M}])|what (?:can|do) (?:you|i ask)|how (?:do|does|can) (?:i use )?(?:you|this|it) (?:work|help)|என்ன கேட்கலாம்|என்ன கேக்கலாம்|என்ன செய்வ");
	}

	private static final Map<Period, Pattern> TIMES = new LinkedHashMap<>();

	static {
		time(Period.OTHER, "\\byears?\\b|\\bdays? ago\\b|\\bweeks? ago\\b|\\bmonths? ago\\b|\\b(?:last|past) \\d+|வருஷ|வருட|ஆண்டு(?!க்கு)|varusha|varuda|முன்னாடி|"
				+ "\\b(?:january|february|april|june|july|august|september|october|november|december)\\b|day before yesterday|முந்தா|tomorrow|நாளை");
		time(Period.LAST_MONTH, "(?:last|previous) month|(?:போன|கடந்த|முந்தைய|சென்ற) ?மா[சத]|pona ?maa?[sdt]");
		time(Period.LAST_WEEK, "(?:last|previous) week|(?:போன|கடந்த|முந்தைய|சென்ற) ?வார|pona ?vaa?ra");
		time(Period.MONTH, "\\bmonth\\b|மாசம்|மாதம்|மாசத்|மாதத்|maasam|masam|madham|maadham");
		time(Period.WEEK, "\\bweek\\b|வாரம்|வாரத்|vaaram|varam");
		time(Period.YESTERDAY, "yesterday|நேத்து|நேற்று|நேத்திக்கு|neth?thu|nethu|netru");
		time(Period.TODAY, "\\btoday|இன்னைக்கு|இன்னிக்கு|இன்று|இன்றைய|inn?ai?kk?u|inniki|indru");
	}

	private static final Pattern ASKING = Pattern.compile("\\?|\\b(?:how|what|which|who|when|why|did|do|does|is|are|can|should|tell|show)\\b"
			+ "|எவ்வளவு|எவ்ளோ|எவ்ளவு|எத்தனை|எத்தன|எது|எதை|என்ன|யார்|யாரு|எப்படி|எப்போ|சொல்லு|காட்டு|evlo|evvalavu|evalavu|eth?thanai|ethana|enna|yaa?ru?\\b|edhu|eppadi|sollu");

	/** "Sold 3 bags for ₹900": something to save, not a question. */
	private static final Pattern TELLING = Pattern.compile("\\b(?:sold|bought|made|spent|paid|vithen|vaa?nginen|senjen)\\b"
			+ "|வித்தேன்|விற்றேன்|வாங்கினேன்|வாங்கினா|செஞ்சேன்|செய்தேன்|கொடுத்தா|குடுத்தா|கட்டினேன்");

	private static final Pattern HOW_MANY = Pattern.compile("how many|எத்தனை|எத்தன|எவ்வளவு|எவ்ளோ|ethana|eth?thanai|evlo|evvalavu");

	private static final Pattern HAVE_LEFT = Pattern.compile("\\bleft\\b|\\bhave\\b|remaining|இருக்கு|irukk?u|மிச்சம்|மீதி|micham");

	/** Asking for reasons or advice, which a figure doesn't answer. */
	private static final Pattern WHY_OR_HOW = Pattern
		.compile("\\bwhy\\b|\\bhow (?:can|do|should|to)\\b|ஏன்|எப்படி|\\byen\\b|\\bean\\b|eppadi|epdi");

	/** Money she owes someone. The app doesn't keep that. */
	private static final Pattern SHE_OWES = Pattern
		.compile("\\b(?:do|did) i owe|\\bi (?:still )?(?:owe|have to pay)|(?:நான்|நாங்க|naan) .*(?:தர|கொடுக்க|குடுக்க|thara|kudukka)");

	/** Asking about everyone who owes her, not one person. */
	private static final Pattern EVERYONE = Pattern.compile("\\bwho\\b|யார்|யாரு|யாரெல்லாம்|yaa?ru?\\b|everyone|customers?|people|\\ball\\b|total|மொத்த|வாடிக்கை"
			+ "|(?:am|is) (?:still )?owed|owe me|to collect|எனக்கு.*வர");

	private QuestionRules() {
	}

	private static void words(Topic topic, String pattern) {
		WORDS.put(topic, Pattern.compile(pattern));
	}

	private static void time(Period period, String pattern) {
		TIMES.put(period, Pattern.compile(pattern));
	}

	/** The time she named, which the language model sometimes makes up. */
	static Period period(String text) {
		return periodIn(clean(text));
	}

	private static String clean(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFC)
			.replaceAll("[\\u200B-\\u200D\\u2060]", "")
			.replace('’', '\'')
			.toLowerCase(Locale.ROOT)
			.strip()
			.replaceAll("\\s+", " ");
	}

	/** @return null when nothing in it is known */
	static Guess read(String text, List<Product> products) {
		String said = clean(text);
		Product product = RuleBasedEntryParser.productIn(said, products);
		Period period = periodIn(said);
		if (!ASKING.matcher(said).find() && TELLING.matcher(said).find() && said.matches(".*\\d.*")) {
			return new Guess(new Question(Topic.RECORD, period, product, null), true);
		}
		Set<Topic> named = EnumSet.noneOf(Topic.class);
		WORDS.forEach((topic, words) -> {
			if (words.matcher(said).find()) {
				named.add(topic);
			}
		});
		if (product != null && HOW_MANY.matcher(said).find() && HAVE_LEFT.matcher(said).find()) {
			// "How many bags are left" is about bags, not money.
			named.remove(Topic.LEFT_OVER);
			named.add(Topic.STOCK);
		}
		if (named.equals(EnumSet.of(Topic.SALES, Topic.SPENDING))) {
			named.clear();
			named.add(Topic.LEFT_OVER);
		}
		for (Topic topic : List.copyOf(named)) {
			if (named.contains(topic)) {
				named.removeAll(WINS_OVER.getOrDefault(topic, Set.of()));
			}
		}
		// Still unclear between several: the first in the list above is the best guess.
		Topic topic = WORDS.keySet().stream().filter(named::contains).findFirst().orElse(null);
		if (topic == null) {
			return null;
		}
		if (topic == Topic.OWED && SHE_OWES.matcher(said).find()) {
			return new Guess(new Question(Topic.I_OWE, period, null, null), true);
		}
		boolean sure = named.size() == 1 && said.split(" ").length <= 14 && !WHY_OR_HOW.matcher(said).find()
				&& (topic != Topic.OWED || EVERYONE.matcher(said).find());
		return new Guess(new Question(topic, period, product, null), sure);
	}

	private static Period periodIn(String said) {
		return TIMES.entrySet()
			.stream()
			.filter(time -> time.getValue().matcher(said).find())
			.map(Map.Entry::getKey)
			.findFirst()
			.orElse(Period.NONE);
	}

}
