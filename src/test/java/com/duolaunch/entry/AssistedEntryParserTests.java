package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AssistedEntryParserTests {

	private String reply;

	private int asked;

	private String instructions;

	private final EntryParser parser = new AssistedEntryParser(new RuleBasedEntryParser(), (about, message, shape) -> {
		asked++;
		instructions = about;
		return Optional.ofNullable(reply);
	});

	private List<DraftEntry> read(String text) {
		return parser.parse(text, EverydaySentences.PRODUCTS);
	}

	private void answers(String... lines) {
		reply = "{\"lines\":[" + String.join(",", lines) + "]}";
	}

	private static String line(String type, String product, double quantity, double total, String customer, double owed,
			boolean paysLater) {
		return """
				{"type":"%s","product":"%s","item":"","quantity":%s,"unit":"","total":%s,"each":0,"customer":"%s",\
				"owed":%s,"paysLater":%s,"daysAgo":0}""".formatted(type, product, quantity, total, customer, owed, paysLater);
	}

	@Test
	void theRulesAnswerAloneWhenTheyAreSure() {
		assertThat(read("Sold 2 crochet bags for 900")).singleElement()
			.satisfies(draft -> assertThat(draft.ai()).isFalse());
		assertThat(asked).isZero();
	}

	/** The model has no kind for a return, and could call it a sale. */
	@Test
	void theModelIsNotAskedAboutReturns() {
		answers(line("SALE", "Murukku", 2, 0, "Lakshmi", 0, false));
		assertThat(read("Lakshmi returned 2 murukku")).singleElement()
			.satisfies(draft -> assertThat(draft.type()).isEqualTo(EntryType.RETURN));
		assertThat(asked).isZero();
	}

	/** It is told never to work out a total, so it would give the full price. */
	@Test
	void theModelIsNotAskedAboutDiscounts() {
		answers(line("SALE", "Murukku", 5, 0, "", 0, false));
		assertThat(read("Sold five murukku with ten percent discount")).singleElement()
			.satisfies(draft -> assertThat(draft.amount()).isEqualByComparingTo("135"));
		assertThat(asked).isZero();
	}

	@Test
	void theModelReadsWhatTheRulesCannot() {
		answers(line("SALE", "Crochet bag", 3, 0, "Lakshmi", 0, true));
		assertThat(read("Lakshmi took three of the crochet bags, will settle on Friday")).singleElement()
			.satisfies(draft -> {
				assertThat(draft.ai()).isTrue();
				assertThat(draft.type()).isEqualTo(EntryType.SALE);
				assertThat(draft.amount()).isEqualByComparingTo("1350");
				assertThat(draft.owed()).isEqualByComparingTo("1350");
			});
	}

	@Test
	void theModelGetsHerProductNamesButNoPrices() {
		read("Finished 6 blouses today");
		assertThat(instructions).contains("Blouse = பிளவுஸ்").doesNotContain("350");
	}

	@Test
	void keepsWhatTheRulesFoundWithoutAnAnswer() {
		assertThat(read("Finished 6 blouses today")).singleElement()
			.satisfies(draft -> assertThat(draft.quantity()).isEqualByComparingTo("6"));
		reply = "not json";
		assertThat(read("Finished 6 blouses today")).singleElement()
			.satisfies(draft -> assertThat(draft.ai()).isFalse());
	}

	@Test
	void dropsMoneyAndNamesSheNeverSaid() {
		answers(line("SALE", "Blouse", 6, 999, "", 0, false));
		assertThat(read("6 blouses went today")).noneMatch(DraftEntry::ai);
		answers(line("SALE", "Blouse", 6, 0, "Devi", 0, false));
		assertThat(read("6 blouses went today")).noneMatch(DraftEntry::ai);
	}

	@Test
	void dropsTheSameMoneySaidAgainAsAPayment() {
		answers(line("SALE", "Key chain", 4, 320, "Anitha", 0, false),
				line("PAYMENT", "", 0, 320, "Anitha", 0, false), line("SALE", "Blouse", 1, 0, "", 0, false));
		assertThat(read("Delivered 4 key chains to Anitha, she gave 320")).singleElement()
			.satisfies(draft -> assertThat(draft.type()).isEqualTo(EntryType.SALE));
	}

	@Test
	void keepsAPaymentForSomethingOlder() {
		answers(line("SALE", "Key chain", 4, 320, "Anitha", 0, false),
				line("PAYMENT", "", 0, 500, "Anitha", 0, false));
		assertThat(read("Delivered 4 key chains to Anitha for 320, and 500 came for her old balance")).hasSize(2);
	}

	@Test
	void takesTheDayFromTheRules() {
		answers(line("MADE", "Adhirasam", 20, 0, "", 0, false));
		assertThat(read("நேத்து 20 அதிரசம் முடிச்சேன்")).singleElement()
			.satisfies(draft -> assertThat(draft.entryDate())
				.isEqualTo(LocalDate.now(ZoneId.of("Asia/Kolkata")).minusDays(1)));
	}

}
