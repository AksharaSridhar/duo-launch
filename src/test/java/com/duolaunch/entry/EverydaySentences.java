package com.duolaunch.entry;

import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Thirty things an owner might say, with what each one means. They were written before looking at how the app reads
 * them, so the score is a fair one.
 */
final class EverydaySentences {

	static final List<Product> PRODUCTS = List.of(product(1, "Murukku", "முறுக்கு", 30),
			product(2, "Adhirasam", "அதிரசம்", 20), product(3, "Crochet bag", "குரோஷே பை", 450),
			product(4, "Key chain", "கீ செயின்", 80), product(5, "Blouse", "பிளவுஸ்", 350),
			product(6, "Lemon pickle", "எலுமிச்சை ஊறுகாய்", 120));

	/** One line she would expect to see. Zero or null means she said nothing about it. */
	record Expected(EntryType type, long product, double quantity, double amount, String customer, double owed,
			int daysAgo) {
	}

	record Sentence(String said, List<Expected> means) {
	}

	static final List<Sentence> ALL = List.of(
			say("Sold 2 crochet bags for 900", sale(3, 2, 900, null, 0)),
			say("3 முறுக்கு வித்தேன்", sale(1, 3, 90, null, 0)),
			say("Lakshmi took three of the crochet bags, will settle on Friday", sale(3, 3, 1350, "Lakshmi", 1350)),
			say("Gave Meena 2 pickle bottles, she'll pay next week", sale(6, 2, 240, "Meena", 240)),
			say("Got 500 from Priya for last week's blouse", payment("Priya", 500)),
			say("Two bags went today, 900 rupees", sale(3, 2, 900, null, 0)),
			say("Delivered 4 key chains to Anitha, she gave 320", sale(4, 4, 320, "Anitha", 0)),
			say("மீனா ரெண்டு பை எடுத்துட்டு போனா, காசு அப்புறம் தரேன்னு சொன்னா", sale(3, 2, 900, "மீனா", 900)),
			say("நூல் வாங்க 250 ரூபா ஆச்சு", purchase(0, 250)),
			say("கடைக்கு போய் மாவு 5 கிலோ எடுத்தேன் 300 ரூபாய்", purchase(5, 300)),
			say("Finished 6 blouses today", made(5, 6)),
			say("இன்னைக்கு 10 ஊறுகாய் பாட்டில் ரெடி பண்ணேன்", made(6, 10)),
			say("Auto charge 80", purchase(0, 80)),
			say("Current bill 640 kattinen", purchase(0, 640)),
			say("Devi akka kitta irundhu 200 vandhuchu", payment("Devi", 200)),
			say("naethu 5 murukku pochu", new Expected(EntryType.SALE, 1, 5, 150, null, 0, 1)),
			say("Someone ordered and collected 12 adhirasam, 240 paid", sale(2, 12, 240, null, 0)),
			say("Handed over 1 blouse to Revathi for 350, balance 150", sale(5, 1, 350, "Revathi", 150)),
			say("Picked up thread and buttons for 180", purchase(0, 180)),
			say("Sold pickle, 3 bottles, 360 total", sale(6, 3, 360, null, 0)),
			say("ப்ளவுஸ் ஒன்னு தேவிக்கு கொடுத்தேன், 350 வாங்கிட்டேன்", sale(5, 1, 350, "தேவி", 0)),
			say("5 crochet bags sold, no no 4 only", sale(3, 4, 1800, null, 0)),
			say("Priya cleared her 300 balance", payment("Priya", 300)),
			say("We stitched 2 blouses and sold 1 for 350", made(5, 2), sale(5, 1, 350, null, 0)),
			say("bag rendu vithachu 900 ku", sale(3, 2, 900, null, 0)),
			say("Exchanged 2 key chains for 160 cash", sale(4, 2, 160, null, 0)),
			say("Half dozen murukku packets sold at 30 each", sale(1, 6, 180, null, 0)),
			say("சரஸ்வதி 3 கீ செயின் கேட்டா, குடுத்துட்டேன், 240 குடுத்தா", sale(4, 3, 240, "சரஸ்வதி", 0)),
			say("Bought 2 kg flour for 120 and 1 litre oil for 180", purchase(2, 120), purchase(1, 180)),
			say("Spent 60 on packing covers", purchase(0, 60)));

	/** Twelve more, written after the model was set up and never used to improve it. */
	static final List<Sentence> UNSEEN = List.of(
			say("Kavitha came and collected 2 blouses, gave 700 cash", sale(5, 2, 700, "Kavitha", 0)),
			say("Paid the tailor helper 400", purchase(0, 400)),
			say("ராணி 4 முறுக்கு எடுத்துக்கிட்டா, நாளைக்கு காசு தருவா", sale(1, 4, 120, "ராணி", 120)),
			say("Completed 3 crochet bags", made(3, 3)),
			say("Selvi settled 450 from last month", payment("Selvi", 450)),
			say("courier ku 90 aachu", purchase(0, 90)),
			say("pickle 5 bottle pochu, 600 vandhuchu", sale(6, 5, 600, null, 0)),
			say("Gave 2 key chains to Uma, she still has to give 60", sale(4, 2, 160, "Uma", 60)),
			say("நேத்து 20 அதிரசம் சுட்டு முடிச்சேன்", new Expected(EntryType.MADE, 2, 20, 0, null, 0, 1)),
			say("Shipped one crochet bag to Divya for 450", sale(3, 1, 450, "Divya", 0)),
			say("எண்ணெய் 2 லிட்டர் எடுத்தேன், 320 ஆச்சு", purchase(2, 320)),
			say("Got rid of 6 adhirasam for 100", sale(2, 6, 100, null, 0)));

	private EverydaySentences() {
	}

	/** What is wrong with a reading, or empty when every line is right. */
	static List<String> mistakes(Sentence sentence, List<DraftEntry> drafts) {
		List<String> wrong = new ArrayList<>();
		if (drafts.size() != sentence.means().size()) {
			wrong.add(drafts.size() + " lines");
			return wrong;
		}
		for (int i = 0; i < drafts.size(); i++) {
			Expected want = sentence.means().get(i);
			DraftEntry got = drafts.get(i);
			if (got.type() != want.type()) {
				wrong.add("type " + got.type());
			}
			if (want.product() != (got.productId() == null ? 0 : got.productId())) {
				wrong.add("product " + got.itemName());
			}
			if (want.type() != EntryType.PAYMENT && !same(want.quantity(), got.quantity())
					&& !(want.type() == EntryType.PURCHASE && want.quantity() == 0)) {
				wrong.add("quantity " + got.quantity());
			}
			if (!same(want.amount(), got.amount())) {
				wrong.add("amount " + got.amount());
			}
			if (!same(want.owed(), got.owed())) {
				wrong.add("owed " + got.owed());
			}
			if (want.customer() == null ? got.customer() != null
					: got.customer() == null || !got.customer().toLowerCase().startsWith(want.customer().toLowerCase())) {
				wrong.add("customer " + got.customer());
			}
			LocalDate date = want.daysAgo() == 0 ? null
					: LocalDate.now(ZoneId.of("Asia/Kolkata")).minusDays(want.daysAgo());
			if (date == null ? got.entryDate() != null : !date.equals(got.entryDate())) {
				wrong.add("date " + got.entryDate());
			}
		}
		return wrong;
	}

	private static boolean same(double want, BigDecimal got) {
		return got == null ? want == 0 : got.compareTo(BigDecimal.valueOf(want)) == 0;
	}

	private static Sentence say(String said, Expected... means) {
		return new Sentence(said, List.of(means));
	}

	private static Expected sale(long product, double quantity, double amount, String customer, double owed) {
		return new Expected(EntryType.SALE, product, quantity, amount, customer, owed, 0);
	}

	private static Expected made(long product, double quantity) {
		return new Expected(EntryType.MADE, product, quantity, 0, null, 0, 0);
	}

	private static Expected purchase(double quantity, double amount) {
		return new Expected(EntryType.PURCHASE, 0, quantity, amount, null, 0, 0);
	}

	private static Expected payment(String customer, double amount) {
		return new Expected(EntryType.PAYMENT, 0, 0, amount, customer, 0, 0);
	}

	private static Product product(long id, String name, String tamilName, int price) {
		Product product = new Product(null, name, tamilName, BigDecimal.valueOf(price), BigDecimal.ONE, BigDecimal.ZERO);
		ReflectionTestUtils.setField(product, "id", id);
		return product;
	}

}
