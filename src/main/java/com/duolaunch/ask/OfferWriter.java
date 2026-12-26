package com.duolaunch.ask;

import static com.duolaunch.entry.WeekInWords.rupees;

import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Drafts a message to her customers with generative AI. In tests the model once added an offer price nobody gave it,
 * so a draft with any number or promise she didn't give is thrown away. After four of those, or without the model,
 * she gets a plain message with fixed words. She reads and changes it before sending it herself.
 */
@Component
class OfferWriter {

	private static final Logger log = LoggerFactory.getLogger(OfferWriter.class);

	private static final int TRIES = 4;

	private static final String INSTRUCTIONS = """
			You write WhatsApp messages that a woman running a small business in Tamil Nadu sends to her customers.
			Write in %s. Sound warm, polite and simple, like a neighbour. No big words.
			Write 2 or 3 short sentences, each on its own line, with one or two fitting emoji in all.
			Use only the facts given. Never mention anything else: no other prices, discounts, dates, time limits, \
			delivery, gifts, stock or quality claims. Never say it is new, has just arrived or is only for today.
			Write amounts exactly as given, with ₹. %s
			Do not sign it or write any name for the sender. Reply with the message only.""";

	private static final Pattern NUMBER = Pattern.compile("\\d[\\d,]*(?:\\.\\d+)?");

	private static final Pattern PROMISE = Pattern.compile("\\bfree\\b|\\bgifts?\\b|deliver|guarantee|\\blimited\\b|today only|only today|hurry|%"
			+ "|இலவச|பரிசு|டெலிவரி|சதவீத|உத்தரவாத|இன்று மட்டும்|இன்னைக்கு மட்டும்|சீக்கிரம்", Pattern.CASE_INSENSITIVE);

	/** Claims models add to anything for sale. "New Year" is fine, and so are all of these in a greeting. */
	private static final Pattern SALES_TALK = Pattern.compile("\\bnew\\b(?!(?: \\w+)? year)|\\btoday\\b|arrived"
			+ "|\\b(?:safe|soft|pure|organic|healthy|best|finest|cheapest|aunty)\\b|பாதுகாப்ப|தரமான|சுத்தமான|ஆரோக்கிய"
			+ "|புதுசா|புதிய(?! ஆண்டு)|புது (?!வருஷ|வருட|ஆண்டு)|வந்திருக்கு|வந்துருக்கு|இன்று|இன்னைக்கு|இன்னிக்கு|வணக்கம் நீங்க",
			Pattern.CASE_INSENSITIVE);

	private static final Pattern TAMIL = Pattern.compile("\\p{IsTamil}");

	/** @param ai whether the model wrote it */
	record Draft(String text, boolean ai) {
	}

	private final LanguageModel model;

	OfferWriter(LanguageModel model) {
		this.model = model;
	}

	/**
	 * @param product what it is about, or null for only a greeting
	 * @param offer the lower price, or null
	 */
	Draft write(Product product, Occasion occasion, BigDecimal offer, String businessName, boolean tamil) {
		String name = product == null ? null : tamil && hasText(product.getTamilName()) ? product.getTamilName()
				: product.getName();
		StringBuilder facts = new StringBuilder();
		if (occasion != null) {
			facts.append("The occasion: ").append(tamil ? occasion.ta : occasion.en).append('\n');
		}
		if (product == null) {
			facts.append("Only a greeting, nothing for sale");
		}
		else {
			facts.append("Product: ").append(name).append('\n');
			facts.append(offer == null ? "Price: " : "Usual price: ").append(rupees(product.getPrice()));
			if (offer != null) {
				facts.append("\nOffer price: ").append(rupees(offer));
			}
		}
		String instructions = INSTRUCTIONS.formatted(
				tamil ? "everyday spoken-style Tamil in Tamil script, using the respectful நீங்க/உங்க forms"
						: "simple Indian English",
				product == null ? "Only wish them well. Do not sell anything."
						: (offer == null ? "There is no offer: say only the price given."
								: "Say both the usual price and the offer price.")
								+ " End by asking them to message if they want it.");
		String avoid = "";
		for (int i = 0; i < TRIES; i++) {
			Optional<String> draft = model.reply(instructions + avoid, facts.toString(), null);
			if (draft.isEmpty()) {
				break;
			}
			// Models like to leave gaps between lines, and to put the whole thing in quotes.
			String text = draft.get().replaceAll("\\s*\\n\\s*", "\n").replaceAll("^[\"“]|[\"”]$", "").strip();
			String added = added(text, product, name, offer, tamil);
			if (added == null) {
				return new Draft(text + "\n" + businessName, true);
			}
			avoid = added.isEmpty() ? "" : "\nYour last draft was refused because it said \"%s\". Leave that out.".formatted(added);
			log.info("Threw away a draft that added something she didn't say");
		}
		return new Draft(plain(product, name, occasion, offer, tamil) + "\n" + businessName, false);
	}

	/** @return the words it added, empty when something else is wrong with it, or null when it keeps to the facts */
	private static String added(String text, Product product, String name, BigDecimal offer, boolean tamil) {
		if (text.length() > 600 || TAMIL.matcher(text).find() != tamil && (name == null || !TAMIL.matcher(name).find())) {
			return "";
		}
		// Her product may have a number or "free" in its name.
		String rest = name == null ? text : text.replace(name, " ");
		Matcher promise = PROMISE.matcher(rest);
		if (promise.find()) {
			return promise.group();
		}
		Matcher talk = SALES_TALK.matcher(rest);
		if (product != null && talk.find()) {
			return talk.group();
		}
		Set<BigDecimal> given = new HashSet<>();
		if (product != null) {
			given.add(product.getPrice().stripTrailingZeros());
		}
		if (offer != null) {
			given.add(offer.stripTrailingZeros());
		}
		Set<BigDecimal> written = new HashSet<>();
		Matcher number = NUMBER.matcher(rest);
		while (number.find()) {
			BigDecimal amount = new BigDecimal(number.group().replace(",", "")).stripTrailingZeros();
			if (!given.contains(amount)) {
				return number.group();
			}
			written.add(amount);
		}
		return written.equals(given) ? null : "";
	}

	private static String plain(Product product, String name, Occasion occasion, BigDecimal offer, boolean tamil) {
		String wish = occasion == null ? tamil ? "வணக்கம்!" : "Hello!" : tamil ? occasion.wishTa : occasion.wishEn;
		if (product == null) {
			return wish + (tamil ? "\nஉங்களுக்கும் உங்கள் குடும்பத்துக்கும் எங்கள் அன்பான வாழ்த்துகள்."
					: "\nWarm wishes to you and your family.");
		}
		String price = rupees(product.getPrice());
		if (offer != null) {
			return wish + (tamil
					? "\n%s: வழக்கமான விலை %s, இப்போது %s.\nவேண்டுமென்றால் எனக்கு மெசேஜ் அனுப்புங்கள்.".formatted(name, price, rupees(offer))
					: "\n%s: usually %s, now %s.\nPlease message me if you would like one.".formatted(name, price, rupees(offer)));
		}
		return wish + (tamil ? "\n%s, விலை %s.\nவேண்டுமென்றால் எனக்கு மெசேஜ் அனுப்புங்கள்.".formatted(name, price)
				: "\n%s, for %s.\nPlease message me if you would like one.".formatted(name, price));
	}

	private static boolean hasText(String text) {
		return text != null && !text.isBlank();
	}

}
