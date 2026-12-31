package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.entry.DraftEntry.Problem;
import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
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

	/** The ten voice notes recorded for testing, as Sarvam wrote them down. */
	@Test
	void readsTheTestRecordings() {
		List<Product> shop = List.of(product("Murukku", "முறுக்கு", "30"), product("Adhirasam", "அதிரசம்", "20"),
				product("Crochet bag", "குரோஷே பை", "100"), product("Blouse", "பிளவுஸ்", "350"),
				product("Churidar", "சுடிதார்", "600"), product("Key chain", "கீ செயின்", "80"));
		check(only(parser.parse("இன்னைக்கு 10 முறுக்கு packet வித்தேன். 1 packet ₹30.", shop)), EntryType.SALE,
				"Murukku", "10", "packet", "300");
		check(only(parser.parse("இன்னைக்கு 3 yarn ₹300-க்கு வாங்கினேன்.", shop)), EntryType.PURCHASE, "yarn", "3", null,
				"300");
		List<DraftEntry> drafts = parser.parse("5 kg அரிசி மாவு ₹250-க்கு வாங்கினேன். அப்புறம் 2 L எண்ணெய் ₹360.", shop);
		assertThat(drafts).hasSize(2);
		check(drafts.get(0), EntryType.PURCHASE, "அரிசி மாவு", "5", "kg", "250");
		check(drafts.get(1), EntryType.PURCHASE, "எண்ணெய்", "2", "litre", "360");
		check(only(parser.parse("இன்னைக்கு 4 blouse தைச்சேன்.", shop)), EntryType.MADE, "Blouse", "4", null, null);
		check(only(parser.parse("கொலுசுக்கு ₹1000 செலவாச்சு.", shop)), EntryType.PURCHASE, "கொலுசு", null, null, "1000");

		// Two products share a word, so she is asked which one.
		DraftEntry chain = only(parser.parse("Today, 6 crochet chain was sold, each costing ₹80.", shop));
		assertThat(chain.amount()).isEqualByComparingTo("480");
		assertThat(chain.problems()).containsExactly(Problem.UNKNOWN_PRODUCT);

		drafts = parser.parse("3 meter துணி ₹450-க்கு வாங்கினேன். 2 சுடிதார் தச்சு ₹1200-க்கு வித்துட்டேன்.", shop);
		assertThat(drafts).hasSize(3);
		check(drafts.get(0), EntryType.PURCHASE, "துணி", "3", "metre", "450");
		check(drafts.get(1), EntryType.MADE, "Churidar", "2", null, null);
		check(drafts.get(2), EntryType.SALE, "Churidar", "2", null, "1200");

		check(only(parser.parse("இன்னைக்கு 8 அதிரசம் வித்தேன். இல்ல இல்ல 6 தான் வித்தேன்.", shop)), EntryType.SALE,
				"Adhirasam", "6", null, "120");

		DraftEntry lakshmi = only(parser.parse("Lakshmi bought 5 bags, ₹500 is yet to be given by her.", shop));
		check(lakshmi, EntryType.SALE, "Crochet bag", "5", null, "500");
		assertThat(lakshmi.customer()).isEqualTo("Lakshmi");
		assertThat(lakshmi.owed()).isEqualByComparingTo("500");

		DraftEntry aishwarya = only(parser.parse(
				"Aishwarya 5 key chain வாங்கினா. ஆனா அந்த 5 key chain-க்கு இன்னும் அவ ₹400 கொடுக்கல.", shop));
		check(aishwarya, EntryType.SALE, "Key chain", "5", null, "400");
		assertThat(aishwarya.customer()).isEqualTo("Aishwarya");
		assertThat(aishwarya.owed()).isEqualByComparingTo("400");
	}

	@Test
	void keepsOnlyTheCorrectedNumber() {
		check(only(parse("Sold 8 adhirasam, no no, only 6")), EntryType.SALE, "Adhirasam", "6", null, "120");
		check(only(parse("sold 8 murukku for ₹240, sorry 6 for ₹180")), EntryType.SALE, "Murukku", "6", null, "180");
	}

	@Test
	void tellsHerBuyingFromACustomerBuying() {
		check(only(parse("I bought 2 kg flour for ₹80")), EntryType.PURCHASE, "flour", "2", "kg", "80");
		check(only(parse("bought 2 kg flour for ₹80")), EntryType.PURCHASE, "flour", "2", "kg", "80");
		DraftEntry sale = only(parse("she bought 3 murukku"));
		check(sale, EntryType.SALE, "Murukku", "3", null, "90");
		assertThat(sale.customer()).isNull();
		DraftEntry devi = only(parse("Devi bought 2 murukku but has not paid"));
		assertThat(devi.customer()).isEqualTo("Devi");
		assertThat(devi.owed()).isEqualByComparingTo("60");
	}

	/** "தேவிக்கு வித்தேன்" names the customer too, not only "தேவி வாங்கினா". */
	@Test
	void readsWhoSheSoldTo() {
		List<Product> shop = List.of(product("Key chain", "கீ செயின்", "80"), product("Crochet bag", "குரோஷே பை", "450"));
		DraftEntry devi = only(parser
			.parse("இன்னைக்கு தேவிக்கு நான் 3 key chain வித்தேன். 1 key chain-ஓட விலை வந்து ₹50.", shop));
		check(devi, EntryType.SALE, "Key chain", "3", null, "150");
		assertThat(devi.customer()).isEqualTo("தேவி");

		Map<String, String> names = Map.ofEntries(Map.entry("பிரியாவுக்கு", "பிரியா"),
				Map.entry("ஐஸ்வர்யாக்கு", "ஐஸ்வர்யா"), Map.entry("குமாருக்கு", "குமார்"),
				Map.entry("ரமேஷுக்கு", "ரமேஷ்"), Map.entry("முருகனுக்கு", "முருகன்"),
				Map.entry("பானுக்கு", "பானு"), Map.entry("முத்துக்கு", "முத்து"),
				Map.entry("செல்வத்துக்கு", "செல்வம்"), Map.entry("Devi-க்கு", "Devi"),
				Map.entry("Priyaவுக்கு", "Priya"), Map.entry("தேவிகிட்ட", "தேவி"),
				Map.entry("தேவி கிட்ட", "தேவி"), Map.entry("தேவி அக்காவுக்கு", "தேவி அக்கா"),
				Map.entry("devikku", "Devi"), Map.entry("priyavukku", "Priya"),
				Map.entry("kumarukku", "Kumar"));
		names.forEach((said, name) -> {
			DraftEntry sale = only(parser.parse(said + " 3 key chain வித்தேன்", shop));
			check(sale, EntryType.SALE, "Key chain", "3", null, "240");
			assertThat(sale.customer()).as(said).isEqualTo(name);
			// The name stays out of a product the app doesn't know.
			assertThat(only(parser.parse(said + " 3 laddu வித்தேன்", shop)).itemName()).as(said).isEqualTo("laddu");
		});
		assertThat(only(parser.parse("sold 3 key chains to Devi for ₹150", shop)).customer()).isEqualTo("Devi");
		assertThat(only(parser.parse("3 key chain தேவிக்கு வித்தேன், இன்னும் ₹100 தரல", shop)).owed())
			.isEqualByComparingTo("100");
	}

	/** Three at ₹50 each is ₹150. She paid ₹100, so ₹50 is left. */
	@Test
	void keepsTheBalanceWithTheSaleItBelongsTo() {
		List<Product> shop = List.of(product("Key chain", "கீ செயின்", "80"));
		for (String said : List.of("தேவி என்கிட்ட 3 key chain ₹50-க்கு வாங்கினா, இன்னும் அவள் ₹50 தரணும்.",
				"என்கிட்ட தேவி 3 key chain ₹50-க்கு வாங்கினா. மீதி ₹50 கொடுக்கணும்",
				"தேவிக்கு 3 key chain ₹50-க்கு வித்தேன், இன்னும் ₹50 தர வேண்டும்",
				"தேவி 3 key chain ₹50-க்கு வாங்கினா, innum ₹50 tharanum",
				"தேவி bought 3 key chain for ₹50, she still has to pay ₹50")) {
			DraftEntry sale = only(parser.parse(said, shop));
			check(sale, EntryType.SALE, "Key chain", "3", null, "150");
			assertThat(sale.customer()).as(said).isEqualTo("தேவி");
			assertThat(sale.owed()).as(said).isEqualByComparingTo("50");
		}
	}

	/** People leave out "₹" and "rupees", so a number beside "pending" is money too. */
	@Test
	void readsWhatIsOwedWithoutARupeeSign() {
		List<Product> shop = List.of(product("Crochet bag", "குரோஷே பை", "100"));
		for (String said : List.of("sold 3 bags for 250 to Devi, 100 pending", "sold 3 bags for 250 to Devi 100 pending",
				"sold 3 bags for 250 to Devi and 100 is pending", "sold 3 bags for ₹250 to Devi, ₹100 pending",
				"sold 3 bags for ₹250 to Devi ₹100 pending", "sold 3 bags to Devi for 250, pending 100",
				"sold 3 bags to Devi for 250, balance 100", "sold 3 bags to Devi for 250 with balance 100",
				"sold 3 bags to Devi for 250, she still owes me 100", "sold 3 bags to Devi for 250 but she owes 100",
				"sold 3 bags to Devi for 250, 100 not paid", "sold 3 bags to Devi for 250, 100 due",
				"sold 3 bags to Devi for 250, 100 rupees yet to be paid", "sold 3 bags to Devi for 250, she has to pay 100 more",
				"sold 3 bags to Devi for 250, hundred pending", "Devi bought 3 bags for 250, 100 pending",
				"Devi bought 3 bags for 250 100 baaki", "Devi 3 bags 250 rupees-ku vaanginaa, innum 100 tharala",
				"Deviக்கு 3 குரோஷே பை 250 ரூபாய்க்கு வித்தேன், இன்னும் 100 தரல",
				"Deviக்கு 3 குரோஷே பை 250 ரூபாய்க்கு வித்தேன், 100 பாக்கி",
				"Deviக்கு 3 குரோஷே பை 250 ரூபாய்க்கு வித்தேன், பாக்கி 100",
				"Deviக்கு 3 குரோஷே பை 250 ரூபாய்க்கு வித்தேன் இன்னும் 100 ரூபாய் கொடுக்கல")) {
			List<DraftEntry> drafts = parser.parse(said, shop);
			assertThat(drafts).as(said).hasSize(1);
			DraftEntry sale = drafts.getFirst();
			assertThat(sale.type()).as(said).isEqualTo(EntryType.SALE);
			assertThat(sale.quantity()).as(said).isEqualByComparingTo("3");
			assertThat(sale.amount()).as(said).isEqualByComparingTo("250");
			assertThat(sale.owed()).as(said).isEqualByComparingTo("100");
			assertThat(sale.customer()).as(said).isEqualTo("Devi");
		}
	}

	/** "She paid 200" right after a sale is part of that sale, not her own spending. */
	@Test
	void takesWhatWasPaidOffTheSaleJustSaid() {
		List<Product> shop = List.of(product("Crochet bag", "குரோஷே பை", "100"));
		for (String said : List.of("sold 3 bags to Devi for 300, she paid 200, 100 pending",
				"sold 3 bags to Devi for 300, 200 paid, 100 pending", "sold 3 bags to Devi for 300, she paid only 200",
				"sold 3 bags to Devi for 300 and she paid ₹200", "sold 3 bags to Devi for 300, paid 200, balance pending",
				"Deviக்கு 3 குரோஷே பை வித்தேன், 200 கொடுத்தா, 100 பாக்கி", "Deviக்கு 3 குரோஷே பை வித்தேன், 200 ரூபாய் தான் கொடுத்தா")) {
			List<DraftEntry> drafts = parser.parse(said, shop);
			assertThat(drafts).as(said).hasSize(1);
			assertThat(drafts.getFirst().amount()).as(said).isEqualByComparingTo("300");
			assertThat(drafts.getFirst().owed()).as(said).isEqualByComparingTo("100");
		}
		assertThat(only(parser.parse("sold 3 bags to Devi for 300, she paid 300", shop)).owed()).isNull();
		assertThat(parser.parse("sold 3 bags for 300, paid 200 for gas", shop)).extracting(DraftEntry::type)
			.containsExactly(EntryType.SALE, EntryType.PURCHASE);
	}

	@Test
	void doesNotTakeACountOrThePriceForWhatIsOwed() {
		List<Product> shop = List.of(product("Crochet bag", "குரோஷே பை", "100"));
		for (String said : List.of("sold 3 bags to Devi for 250, not paid for 3 bags", "sold 3 bags to Devi for 250 on credit",
				"sold 3 bags to Devi for 250, all pending", "Devi bought 3 bags for ₹250 but has not paid")) {
			DraftEntry sale = only(parser.parse(said, shop));
			assertThat(sale.amount()).as(said).isEqualByComparingTo("250");
			assertThat(sale.owed()).as(said).isEqualByComparingTo("250");
		}
		check(only(parser.parse("sold 3 bags for 250", shop)), EntryType.SALE, "Crochet bag", "3", null, "250");
		assertThat(only(parser.parse("sold 3 bags for 250", shop)).owed()).isNull();
	}

	@Test
	void takesAPriceAsEachOnlyWhenItIsTooLowForAll() {
		List<Product> shop = List.of(product("Key chain", "கீ செயின்", "80"));
		check(only(parser.parse("sold 3 key chains for ₹200", shop)), EntryType.SALE, "Key chain", "3", null, "200");
		check(only(parser.parse("sold 3 key chains for ₹80", shop)), EntryType.SALE, "Key chain", "3", null, "240");
		check(only(parser.parse("sold 1 key chain for ₹50", shop)), EntryType.SALE, "Key chain", "1", null, "50");
		check(only(parser.parse("sold 3 key chains for total ₹70", shop)), EntryType.SALE, "Key chain", "3", null, "70");
	}

	@Test
	void doesNotTakeWhatSheOwesForACustomersBalance() {
		assertThat(parse("தேவிக்கு 5 முறுக்கு வித்தேன், நான் கடைக்கு ₹50 தரணும்").getFirst().owed()).isNull();
		assertThat(parse("sold 5 murukku to Devi, I have to pay ₹50 for gas").getFirst().owed()).isNull();
	}

	@Test
	void doesNotTakeOtherWordsForACustomer() {
		for (String said : List.of("10 முறுக்கு விற்றேன்", "முறுக்கு 10 வித்தேன்", "2 குரோஷே பை 900 ரூபாய்க்கு விற்றேன்",
				"2 குரோஷே பை ₹900-க்கு வித்தேன்", "5 முறுக்கு ஐநூறுக்கு வித்தேன்", "5 முறுக்கு ஆயிரத்துக்கு வித்தேன்",
				"இன்னைக்கு 5 அதிரசம் வித்தேன்", "அவளுக்கு 5 முறுக்கு வித்தேன்", "sold 5 murukku to her",
				"sold 5 murukku to a customer", "விளக்கு 5 வித்தேன்", "pathu murukku vithen")) {
			assertThat(only(parse(said)).customer()).as(said).isNull();
		}
		assertThat(only(parse("கொலுசுக்கு ₹1000 செலவாச்சு")).customer()).isNull();
	}

	@Test
	void readsSpokenNumbers() {
		check(only(parse("sold ten murukku packets")), EntryType.SALE, "Murukku", "10", "packet", "300");
		check(only(parse("bought five kg flour for three hundred rupees")), EntryType.PURCHASE, "flour", "5", "kg", "300");
		check(only(parse("அஞ்சு அதிரசம் நூத்தி ஐம்பது ரூபாய்க்கு வித்தேன்")), EntryType.SALE, "Adhirasam", "5", null,
				"150");
		check(only(parse("3 கிலோ சர்க்கரை ஐநூறுக்கு வாங்கினேன்")), EntryType.PURCHASE, "சர்க்கரை", "3", "kg", "500");
		check(only(parse("sold a dozen murukku")), EntryType.SALE, "Murukku", "12", null, "360");
		check(only(parse("அரை கிலோ நெய் 300 ரூபாய்க்கு வாங்கினேன்")), EntryType.PURCHASE, "நெய்", "0.5", "kg", "300");
		check(only(parse("bought yarn for 2k")), EntryType.PURCHASE, "yarn", null, null, "2000");
	}

	@Test
	void takesTheRightPartsOfAReturnAndASale() {
		for (String said : List.of("Lakshmi returned 1 murukku and took 2 adhirasam", "Lakshmi returned a murukku and then she bought 2 adhirasam",
				"லக்ஷ்மி ஒரு முறுக்கு திருப்பி கொடுத்துட்டு 2 அதிரசம் வாங்கினா")) {
			List<DraftEntry> drafts = parse(said);
			assertThat(drafts).as(said).extracting(DraftEntry::type).containsExactly(EntryType.RETURN, EntryType.SALE);
			assertThat(drafts).as(said).extracting(DraftEntry::itemName).containsExactly("Murukku", "Adhirasam");
			assertThat(drafts.get(1).customer()).as(said).isIn("Lakshmi", "லக்ஷ்மி");
			assertNumber(drafts.get(0).quantity(), "1");
			assertNumber(drafts.get(1).quantity(), "2");
		}
		assertThat(parse("Lakshmi returned 1 murukku and bought oil for 100")).extracting(DraftEntry::type)
			.containsExactly(EntryType.RETURN, EntryType.PURCHASE);
	}

	@Test
	void keepsReturnsAndPlansFromTheModel() {
		for (String said : List.of("லக்ஷ்மி ஒரு முறுக்கு திருப்பி கொடுத்துட்டு 2 அதிரசம் வாங்கினா",
				"Lakshmi returned 1 murukku and took 2 adhirasam", "Lakshmi cancelled 2 murukku")) {
			assertThat(RuleBasedEntryParser.isBeyondTheModel(said, products)).as(said).isTrue();
		}
		assertThat(RuleBasedEntryParser.isBeyondTheModel("Lakshmi took 2 adhirasam", products)).isFalse();
	}

	@Test
	void asksAboutWhatHasNotHappened() {
		for (String said : List.of("Lakshmi cancelled her order of 2 murukku", "Lakshmi will buy 3 murukku tomorrow",
				"threw away 2 murukku", "exchanged a murukku for 2 adhirasam",
				"லக்ஷ்மி 2 முறுக்கு கேன்சல் பண்ணிட்டா")) {
			assertThat(parse(said)).as(said).singleElement().satisfies(draft -> assertThat(draft.type()).isNull());
		}
	}

	@Test
	void readsOneOfSomething() {
		check(only(parse("sold a crochet bag")), EntryType.SALE, "Crochet bag", "1", null, "450");
		check(only(parse("sold an old crochet bag for ₹300")), EntryType.SALE, "Crochet bag", "1", null, "300");
		DraftEntry back = only(parse("Lakshmi returned a bag"));
		assertThat(back.type()).isEqualTo(EntryType.RETURN);
		assertNumber(back.quantity(), "1");
		assertThat(only(parse("sold a few murukku")).quantity()).isNull();
		assertThat(only(parse("sold bags to a friend")).quantity()).isNull();
	}

	@Test
	void readsPaidInEverydayTamil() {
		for (String said : List.of("லக்ஷ்மி 200 கொடுத்துட்டா", "லக்ஷ்மி 200 குடுத்துட்டா", "Lakshmi 200 kuduthutta")) {
			DraftEntry paid = only(parse(said));
			assertThat(paid.type()).as(said).isEqualTo(EntryType.PAYMENT);
			assertNumber(paid.amount(), "200");
		}
		assertThat(only(parse("தேவி 2 பைய திருப்பி கொடுத்துட்டா")).type()).isEqualTo(EntryType.RETURN);
	}

	@Test
	void readsEarlierDays() {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		assertThat(only(parse("yesterday sold 5 murukku")).entryDate()).isEqualTo(today.minusDays(1));
		assertThat(only(parse("நேத்து 5 முறுக்கு வித்தேன்")).entryDate()).isEqualTo(today.minusDays(1));
		assertThat(only(parse("day before yesterday made 10 murukku")).entryDate()).isEqualTo(today.minusDays(2));
		DraftEntry bags = only(parse("sold 2 crochet bags 3 days ago"));
		check(bags, EntryType.SALE, "Crochet bag", "2", null, "900");
		assertThat(bags.entryDate()).isEqualTo(today.minusDays(3));
		assertThat(parse("Yesterday, sold 4 adhirasam and today sold 3 murukku")).extracting(DraftEntry::entryDate)
			.containsExactly(today.minusDays(1), null);
		assertThat(parse("Sold 4 adhirasam and 3 murukku yesterday")).extracting(DraftEntry::entryDate)
			.containsExactly(today.minusDays(1), today.minusDays(1));
		assertThat(parse("Sold 4 adhirasam today and 3 murukku yesterday")).extracting(DraftEntry::entryDate)
			.containsExactly(null, today.minusDays(1));
		assertThat(parse("Sold 4 adhirasam. Bought oil for 100 yesterday")).extracting(DraftEntry::entryDate)
			.containsExactly(null, today.minusDays(1));
		assertThat(parse("Lakshmi returned a murukku and took 2 adhirasam last week"))
			.allSatisfy(draft -> assertThat(draft.problems()).contains(DraftEntry.Problem.UNKNOWN_DAY));
		assertThat(only(parse("sold 5 murukku")).entryDate()).isNull();
	}

	@Test
	void readsTamilInEnglishLetters() {
		check(only(parse("pathu murukku vithen")), EntryType.SALE, "Murukku", "10", null, "300");
		check(only(parse("rendu kilo maavu vaanginen ₹200")), EntryType.PURCHASE, "maavu", "2", "kg", "200");
		check(only(parse("naan 5 murukku senjen")), EntryType.MADE, "Murukku", "5", null, null);
		DraftEntry priya = only(parse("Priya 3 adhirasam vaanginaa, innum ₹60 kudukala"));
		check(priya, EntryType.SALE, "Adhirasam", "3", null, "60");
		assertThat(priya.customer()).isEqualTo("Priya");
		assertThat(priya.owed()).isEqualByComparingTo("60");
	}

	@Test
	void readsBillsAndMoreUnits() {
		check(only(parse("கரண்ட் பில் 800 ரூபாய் கட்டினேன்")), EntryType.PURCHASE, "கரண்ட் பில்", null, null, "800");
		check(only(parse("current bill ₹800 kattinen")), EntryType.PURCHASE, "current bill", null, null, "800");
		check(only(parse("bought 2 boxes of thread for ₹150")), EntryType.PURCHASE, "thread", "2", "box", "150");
	}

	@Test
	void readsPaymentsFromCustomers() {
		for (String said : List.of("Lakshmi paid ₹300", "லக்ஷ்மி 300 ரூபாய் கொடுத்தா", "Lakshmi ₹300 kuduthaa",
				"received ₹300 from Lakshmi", "lakshmi gave 300 rupees")) {
			DraftEntry payment = only(parse(said));
			assertThat(payment.type()).as(said).isEqualTo(EntryType.PAYMENT);
			assertThat(payment.customer()).as(said).isIn("Lakshmi", "லக்ஷ்மி");
			assertThat(payment.amount()).as(said).isEqualByComparingTo("300");
			assertThat(payment.problems()).as(said).isEmpty();
		}
	}

	@Test
	void keepsHerOwnPaymentsAsSpending() {
		check(only(parse("paid 200 for gas")), EntryType.PURCHASE, "gas", null, null, "200");
		check(only(parse("I paid ₹800 current bill")), EntryType.PURCHASE, "current bill", null, null, "800");
		check(only(parse("spent 150 on auto")), EntryType.PURCHASE, "auto", null, null, "150");
		DraftEntry paidSale = only(parse("Lakshmi paid ₹900 for 2 crochet bags"));
		check(paidSale, EntryType.SALE, "Crochet bag", "2", null, "900");
		assertThat(paidSale.customer()).isEqualTo("Lakshmi");
		assertThat(paidSale.owed()).isNull();
	}

	@Test
	void readsThingsGivenBack() {
		for (String said : List.of("Lakshmi returned 2 murukku", "Lakshmi brought back 2 murukku",
				"Lakshmi gave 2 murukku back", "got 2 murukku back from Lakshmi", "லக்ஷ்மி 2 முறுக்கு திருப்பி கொடுத்தா",
				"Lakshmi 2 murukku thiruppi kuduthaa")) {
			DraftEntry draft = only(parse(said));
			assertThat(draft.type()).as(said).isEqualTo(EntryType.RETURN);
			assertThat(draft.customer()).as(said).isIn("Lakshmi", "லக்ஷ்மி");
			assertThat(draft.restocked()).as(said).isTrue();
			assertThat(draft.itemName()).as(said).isEqualTo("Murukku");
			assertNumber(draft.quantity(), "2");
			assertThat(draft.amount()).as(said).isNull();
		}
	}

	@Test
	void keepsReturnsApartFromSalesAndPayments() {
		List<DraftEntry> drafts = parse("Sold 5 adhirasam, Lakshmi returned 2 murukku");
		assertThat(drafts).extracting(DraftEntry::type).containsExactly(EntryType.SALE, EntryType.RETURN);
		assertThat(parse("Lakshmi returned 2 murukku and 3 adhirasam")).extracting(DraftEntry::type)
			.containsExactly(EntryType.RETURN, EntryType.RETURN);
		assertThat(parse("Lakshmi returned 2 murukku and 3 adhirasam")).extracting(DraftEntry::customer)
			.containsExactly("Lakshmi", "Lakshmi");
		assertThat(parse("Sold 5 adhirasam and 3 murukku, Lakshmi returned 2 murukku")).extracting(DraftEntry::type)
			.containsExactly(EntryType.SALE, EntryType.SALE, EntryType.RETURN);

		DraftEntry paidBack = only(parse("Lakshmi returned 300"));
		assertThat(paidBack.type()).isEqualTo(EntryType.PAYMENT);
		assertNumber(paidBack.amount(), "300");
	}

	@Test
	void readsWhatAReturnWasWorthAndWhetherItWasDamaged() {
		for (String said : List.of("Lakshmi returned 2 murukku for ₹50", "Lakshmi returned 2 murukku, I gave her ₹50 back",
				"லக்ஷ்மி 2 முறுக்கு திருப்பி கொடுத்தா, 50 ரூபாய் கொடுத்தேன்")) {
			DraftEntry draft = only(parse(said));
			assertThat(draft.type()).as(said).isEqualTo(EntryType.RETURN);
			assertNumber(draft.quantity(), "2");
			assertNumber(draft.amount(), "50");
			assertThat(draft.problems()).as(said).isEmpty();
		}
		assertThat(only(parse("Lakshmi returned 2 broken murukku")).restocked()).isFalse();
		DraftEntry bag = only(parse("தேவி ஒரு பை திருப்பி கொடுத்தா"));
		assertThat(bag.type()).isEqualTo(EntryType.RETURN);
		assertThat(bag.itemName()).isEqualTo("Crochet bag");
		assertThat(bag.customer()).isEqualTo("தேவி");
		assertNumber(bag.quantity(), "1");
		assertThat(only(parse("தேவி 2 பை ரிட்டர்ன் பண்ணிட்டா")).type()).isEqualTo(EntryType.RETURN);
		assertThat(only(parse("I returned 2 murukku")).customer()).isNull();
	}

	/** With ids, as a discount is worked out from the saved product. */
	private List<DraftEntry> sell(String text) {
		return parser.parse(text, EverydaySentences.PRODUCTS);
	}

	@Test
	void takesADiscountOffTheUsualPrice() {
		for (String said : List.of("Sold 5 murukku with 10% discount", "Sold 5 murukku at 10% off",
				"Sold 5 murukku, 10% discount", "Gave 10% discount and sold 5 murukku", "Sold 5 murukku and gave a 10% discount", "Sold 5 murukku with a discount of 10%",
				"Sold 5 murukku with ₹15 discount", "Sold 5 murukku with Rs.15 off", "Sold 5 murukku with ₹3 off each",
				"Sold 5 murukku for ₹150 with 10% discount", "Sold 5 murukku at 30 rupees each with 10% discount",
				"10% தள்ளுபடியில் 5 முறுக்கு வித்தேன்", "5 முறுக்கு 10% தள்ளுபடி போட்டு வித்தேன்",
				"5 முறுக்கு வித்தேன், 10% தள்ளுபடி கொடுத்தேன்", "Sold 4 murukku, no no, 5 with 10% discount",
				"Sold 5 murukku with ten percent discount")) {
			List<DraftEntry> drafts = sell(said);
			assertThat(drafts).as(said).hasSize(1);
			assertThat(drafts.getFirst().type()).as(said).isEqualTo(EntryType.SALE);
			assertThat(drafts.getFirst().itemName()).as(said).isEqualTo("Murukku");
			assertThat(drafts.getFirst().quantity()).as(said).isEqualByComparingTo("5");
			assertThat(drafts.getFirst().amount()).as(said).isEqualByComparingTo("135");
			assertThat(drafts.getFirst().problems()).as(said).isEmpty();
		}
	}

	@Test
	void keepsWhatIsOwedAndPaidRightAfterADiscount() {
		DraftEntry credit = only(sell("Devi bought 5 murukku with ₹15 discount on credit"));
		assertThat(credit.customer()).isEqualTo("Devi");
		assertNumber(credit.amount(), "135");
		assertNumber(credit.owed(), "135");
		DraftEntry part = only(sell("Sold 5 murukku to Devi with 10% discount, she paid 100"));
		assertNumber(part.amount(), "135");
		assertNumber(part.owed(), "35");
	}

	@Test
	void keepsAPriceSheSaidWithADiscount() {
		assertNumber(only(sell("Sold 5 murukku for ₹140 with 10% discount")).amount(), "140");
		assertNumber(only(sell("Bought 5 kg flour for ₹270 with 10% discount")).amount(), "270");
		// More off than the whole price can't be right, so she is asked.
		assertThat(only(sell("Sold 1 murukku with ₹50 off")).problems()).contains(Problem.MISSING_AMOUNT);
	}

	@Test
	void sharesADiscountBetweenThingsSoldTogether() {
		for (String said : List.of("Sold 3 murukku and 2 crochet bags with 10% discount",
				"Sold 3 murukku and 2 crochet bags, 10% discount", "Sold 3 murukku, 2 crochet bags. Gave 10% discount",
				"With 10% discount sold 3 murukku and 2 crochet bags", "Gave 10% discount and sold 3 murukku and 2 crochet bags",
				"Devi bought 3 murukku and 2 crochet bags with 10% discount",
				"Sold 3 murukku with 10% discount and 2 crochet bags with 10% discount",
				"3 முறுக்கு, 2 குரோஷே பை 10% தள்ளுபடியில் வித்தேன்", "10% தள்ளுபடியில் 3 முறுக்கு, 2 குரோஷே பை வித்தேன்")) {
			assertAmounts(said, "81", "810");
		}
		assertAmounts("Sold 3 murukku and 2 crochet bags with ₹5 off each", "75", "890");
	}

	@Test
	void keepsADiscountToWhatItWasSaidOf() {
		assertAmounts("Sold 3 murukku with 10% discount and 2 crochet bags", "81", "900");
		assertAmounts("Sold 3 murukku and sold 2 crochet bags with 10% discount", "90", "810");
		assertAmounts("Sold 3 murukku and 2 crochet bags with 10% discount on the bags", "90", "810");
		assertAmounts("Sold 3 murukku and 2 crochet bags, 10% discount on the murukku", "81", "900");
		assertAmounts("Sold 3 murukku and 2 crochet bags with 10% discount on the murukku", "81", "900");
		assertAmounts("Sold 3 murukku with 20% off and 2 crochet bags with 10% off", "72", "810");
		assertAmounts("Sold 3 murukku to Devi and 2 to Priya with 10% discount", "90", "54");
		// ₹20 off the whole sale comes off once.
		assertAmounts("Sold 3 murukku and 2 crochet bags with ₹20 discount", "90", "880");
	}

	@Test
	void readsOtherWaysOfSayingADiscount() {
		for (String said : List.of("Sold 5 murukku for 15 less", "Sold 5 murukku 15 rupees less", "Sold 5 murukku 10% less",
				"5 முறுக்கு 15 ரூபாய் கம்மியா வித்தேன்", "5 முறுக்கு வித்தேன், 15 ரூபாய் குறைச்சு கொடுத்தேன்",
				"5 முறுக்கு 10% குறைச்சு வித்தேன்", "5 murukku 15 rooba kammiya vithen")) {
			assertAmounts(said, "135");
		}
		assertAmounts("Sold 4 murukku at half price", "60");
		assertAmounts("4 முறுக்கு பாதி விலைக்கு வித்தேன்", "60");
		// Not money off.
		assertThat(sell("Sold 5 murukku, 20 less than yesterday")).allSatisfy(draft -> assertThat(draft.discount()).isNull());
	}

	@Test
	void takesADiscountForBothOffBoth() {
		for (String said : List.of("Sold 3 murukku to Devi and 2 to Priya, 10% discount for both",
				"Sold 3 murukku to Devi and 2 to Priya with 10% discount for both",
				"Sold 3 murukku to Devi and sold 2 to Priya. Gave both 10% discount",
				"Sold 3 murukku to Devi and 2 to Priya, 10% discount for both Devi and Priya",
				"தேவிக்கு 3 முறுக்கு, பிரியாவுக்கு 2 வித்தேன், ரெண்டு பேருக்கும் 10% தள்ளுபடி")) {
			assertAmounts(said, "81", "54");
		}
		assertAmounts("Sold 3 murukku to Devi and 2 to Priya, ₹10 discount for both", "80", "50");
		assertAmounts("Sold 3 murukku and 2 crochet bags, ₹20 off on all", "90", "880");
		LocalDate yesterday = LocalDate.now(ZoneId.of("Asia/Kolkata")).minusDays(1);
		assertThat(sell("Sold 3 murukku to Devi and 2 to Priya yesterday, 10% discount for both"))
			.extracting(DraftEntry::entryDate)
			.containsExactly(yesterday, yesterday);
	}

	@Test
	void saysWhichDiscountItTookOff() {
		assertThat(only(sell("Sold 5 murukku with 10% discount")).discount().percent()).isTrue();
		assertThat(only(sell("Sold 5 murukku to Devi with 10% discount, she paid 100")).discount()).isNotNull();
		// Her own price isn't worked out from it, and an unknown product gets it once she picks one.
		assertThat(only(sell("Sold 5 murukku for ₹140 with 10% discount")).discount()).isNull();
		assertThat(only(sell("Sold 2 laddu with 10% discount")).discount()).isNotNull();
	}

	private void assertAmounts(String said, String... amounts) {
		List<DraftEntry> drafts = sell(said);
		assertThat(drafts).as(said).hasSize(amounts.length);
		for (int i = 0; i < amounts.length; i++) {
			assertThat(drafts.get(i).type()).as(said).isEqualTo(EntryType.SALE);
			assertThat(drafts.get(i).amount()).as(said).isEqualByComparingTo(amounts[i]);
		}
	}

	@Test
	void sharesTheProductBetweenCustomers() {
		for (String said : List.of("Sold 3 murukku to Devi and 2 to Priya", "Sold 3 murukku to Devi, 2 more to Priya",
				"Sold 3 murukku to Devi and sold 2 to Priya", "Devi bought 3 murukku and Priya bought 2",
				"Sold 3 to Devi and 2 murukku to Priya")) {
			List<DraftEntry> drafts = parse(said);
			assertThat(drafts).as(said).hasSize(2);
			check(drafts.get(0), EntryType.SALE, "Murukku", "3", null, "90");
			check(drafts.get(1), EntryType.SALE, "Murukku", "2", null, "60");
			assertThat(drafts).extracting(DraftEntry::customer).containsExactly("Devi", "Priya");
		}
		for (String said : List.of("தேவிக்கு 3 முறுக்கு, பிரியாவுக்கு 2 வித்தேன்", "தேவிக்கு 3, பிரியாவுக்கு 2 முறுக்கு வித்தேன்")) {
			List<DraftEntry> drafts = parse(said);
			assertThat(drafts).as(said).hasSize(2);
			check(drafts.get(0), EntryType.SALE, "Murukku", "3", null, "90");
			check(drafts.get(1), EntryType.SALE, "Murukku", "2", null, "60");
			assertThat(drafts).extracting(DraftEntry::customer).containsExactly("தேவி", "பிரியா");
		}
		assertThat(parse("Sold 3 murukku to Devi, 2 to Priya and 4 to Meena")).extracting(DraftEntry::itemName)
			.containsExactly("Murukku", "Murukku", "Murukku");
	}

	@Test
	void doesNotGuessTheProductWhenSheNamedAnother() {
		List<DraftEntry> drafts = parse("Sold 3 murukku to Devi and 2 laddu to Priya");
		assertThat(drafts.get(1).itemName()).isEqualTo("laddu");
		assertThat(drafts.get(1).problems()).contains(Problem.UNKNOWN_PRODUCT);
		assertThat(parse("Sold 3 murukku to Devi and 2 adhirasam to Priya")).extracting(DraftEntry::itemName)
			.containsExactly("Murukku", "Adhirasam");
		// What came back says nothing about what was sold.
		assertThat(parse("Lakshmi returned 3 murukku, sold 2 to Priya").get(1).problems()).contains(Problem.UNKNOWN_PRODUCT);
	}

	private static DraftEntry only(List<DraftEntry> drafts) {
		assertThat(drafts).hasSize(1);
		return drafts.getFirst();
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
