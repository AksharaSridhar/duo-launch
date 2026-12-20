package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.entry.DraftEntry.Problem;
import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class RuleBasedEntryParserTests {

	private final List<Product> products = List.of(product("Murukku", "முறுக்கு", "30"),
			product("Adhirasam", "அதிரசம்", "20"), product("Ragi Murukku", null, "45"),
			product("Crochet bag", "குரோஷே பை", "450"));

	private final RuleBasedEntryParser parser = new RuleBasedEntryParser();

	@Test
	void readsThePitchExample() {
		List<DraftEntry> drafts = parse("Sold 10 murukku packets, bought 5 kg flour for ₹300");
		assertThat(drafts).hasSize(2);
		check(drafts.get(0), EntryType.SALE, "Murukku", "10", "packet", "300");
		check(drafts.get(1), EntryType.PURCHASE, "flour", "5", "kg", "300");
	}

	@Test
	void readsTamil() {
		List<DraftEntry> drafts = parse("10 முறுக்கு பாக்கெட் விற்றேன், 5 கிலோ மாவு 300 ரூபாய்க்கு வாங்கினேன்");
		assertThat(drafts).hasSize(2);
		check(drafts.get(0), EntryType.SALE, "Murukku", "10", "packet", "300");
		check(drafts.get(1), EntryType.PURCHASE, "மாவு", "5", "kg", "300");
	}

	/** The example shown in the app, in both languages. */
	@Test
	void readsCraftBusinesses() {
		List<DraftEntry> drafts = parse("Sold 2 crochet bags for ₹900, bought 3 balls of yarn for ₹300");
		assertThat(drafts).hasSize(2);
		check(drafts.get(0), EntryType.SALE, "Crochet bag", "2", null, "900");
		check(drafts.get(1), EntryType.PURCHASE, "yarn", "3", "ball", "300");

		drafts = parse("2 குரோஷே பை 900 ரூபாய்க்கு விற்றேன், 3 பந்து நூல் 300 ரூபாய்க்கு வாங்கினேன்");
		assertThat(drafts).hasSize(2);
		check(drafts.get(0), EntryType.SALE, "Crochet bag", "2", null, "900");
		check(drafts.get(1), EntryType.PURCHASE, "நூல்", "3", "ball", "300");

		check(parse("stitched 4 crochet bags").getFirst(), EntryType.MADE, "Crochet bag", "4", null, null);
		check(parse("bought 5 metres cloth for 600 rupees").getFirst(), EntryType.PURCHASE, "cloth", "5", "metre",
				"600");
	}

	@Test
	void sharesOneVerbBetweenItems() {
		assertThat(parse("Sold 10 murukku and 5 adhirasam")).extracting(DraftEntry::type)
			.containsExactly(EntryType.SALE, EntryType.SALE);
		assertThat(parse("10 முறுக்கு, 5 அதிரசம் விற்றேன், 2 கிலோ மாவு 80 ரூபாய் வாங்கினேன்")).extracting(DraftEntry::type)
			.containsExactly(EntryType.SALE, EntryType.SALE, EntryType.PURCHASE);
	}

	@Test
	void handlesMoneyFormats() {
		check(parse("bought 2.5kg sugar for Rs. 1,250.50").getFirst(), EntryType.PURCHASE, "sugar", "2.5", "kg",
				"1250.50");
		check(parse("sold 4 murukku at 25 rupees each").getFirst(), EntryType.SALE, "Murukku", "4", null, "100");
		check(parse("spent 200 rupees on gas").getFirst(), EntryType.PURCHASE, "gas", null, null, "200");
	}

	@Test
	void prefersTheLongerProductName() {
		check(parse("made 12 ragi murukku").getFirst(), EntryType.MADE, "Ragi Murukku", "12", null, null);
	}

	@Test
	void asksInsteadOfGuessing() {
		assertThat(parse("sold 3 laddu").getFirst().problems()).containsExactly(Problem.UNKNOWN_PRODUCT,
				Problem.MISSING_AMOUNT);
		assertThat(parse("sold murukku").getFirst().problems()).contains(Problem.MISSING_QUANTITY);
		assertThat(parse("bought 5 kg flour").getFirst().problems()).containsExactly(Problem.MISSING_AMOUNT);
		assertThat(parse("10 murukku").getFirst().problems()).contains(Problem.UNKNOWN_TYPE);
	}

	private List<DraftEntry> parse(String text) {
		return parser.parse(text, products);
	}

	private static Product product(String name, String tamilName, String price) {
		return new Product(null, name, tamilName, new BigDecimal(price), BigDecimal.TEN, BigDecimal.ZERO);
	}

	private static void check(DraftEntry draft, EntryType type, String item, String quantity, String unit,
			String amount) {
		assertThat(draft.type()).isEqualTo(type);
		assertThat(draft.itemName()).isEqualTo(item);
		assertThat(draft.unit()).isEqualTo(unit);
		assertNumber(draft.quantity(), quantity);
		assertNumber(draft.amount(), amount);
		assertThat(draft.problems()).isEmpty();
	}

	private static void assertNumber(BigDecimal actual, String expected) {
		if (expected == null) {
			assertThat(actual).isNull();
		}
		else {
			assertThat(actual).isEqualByComparingTo(expected);
		}
	}

}
