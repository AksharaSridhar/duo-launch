package com.duolaunch.ask;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class QuestionRulesTests {

	private static final List<Product> PRODUCTS = List.of(product("Crochet bag", "குரோஷே பை"),
			product("Key chain", "கீ செயின்"), product("Coaster set", "கோஸ்டர் செட்"));

	private static Product product(String name, String tamilName) {
		return new Product(null, name, tamilName, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ONE);
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			How much profit did I make this week?      | PROFIT      | WEEK
			இந்த வாரம் எவ்வளவு லாபம்?                    | PROFIT      | WEEK
			indha maasam evlo laabam                   | PROFIT      | MONTH
			Did I make a loss last month?              | PROFIT      | LAST_MONTH
			What are my sales today?                   | SALES       | TODAY
			இன்னைக்கு எவ்வளவு வித்தேன்?                  | SALES       | TODAY
			நேத்து எவ்ளோ வித்திருக்கேன்                   | SALES       | YESTERDAY
			How much did I spend last week?            | SPENDING    | LAST_WEEK
			போன மாசம் எவ்வளவு செலவு?                    | SPENDING    | LAST_MONTH
			How much money is left after spending?     | LEFT_OVER   | NONE
			இந்த வாரம் மீதி எவ்வளவு?                     | LEFT_OVER   | WEEK
			Did I sell more than I spent this month?   | LEFT_OVER   | MONTH
			Who still owes me money?                   | OWED        | NONE
			யார் பணம் தரணும்?                            | OWED        | NONE
			yaaru innum tharala                        | OWED        | NONE
			How much do I owe the yarn shop?          | I_OWE       | NONE
			What sells the most?                       | BEST_SELLER | NONE
			எது நல்லா விக்குது?                          | BEST_SELLER | NONE
			What is in stock?                          | STOCK       | NONE
			கையிருப்பு எவ்வளவு?                          | STOCK       | NONE
			What is running low?                       | LOW_STOCK   | NONE
			எது தீர்ந்து போச்சு?                          | LOW_STOCK   | NONE
			Are my prices okay?                        | PRICE       | NONE
			What should I make next?                   | MAKE_MORE   | NONE
			அடுத்து என்ன செய்யலாம்?                      | MAKE_MORE   | NONE
			Which government scheme gives a loan?      | SCHEMES     | NONE
			அரசுத் திட்டம் ஏதாவது இருக்கா?               | SCHEMES     | NONE
			I need papers for a bank loan              | LOAN        | NONE
			Write a Pongal offer message               | MESSAGE     | NONE
			பொங்கல் வாழ்த்து எழுதிக் கொடு                 | MESSAGE     | NONE
			வணக்கம்                                     | HELP        | NONE
			What can I ask?                            | HELP        | NONE
			Sold 3 bags for ₹900                       | RECORD      | NONE
			இன்னைக்கு 3 பை 900 ரூபாய்க்கு வித்தேன்         | RECORD      | TODAY""")
	void knowsTheUsualQuestions(String text, Topic topic, Period period) {
		QuestionRules.Guess guess = QuestionRules.read(text, PRODUCTS);
		assertThat(guess).as(text).isNotNull();
		assertThat(guess.question().topic()).as(text).isEqualTo(topic);
		assertThat(guess.question().period()).as(text).isEqualTo(period);
		assertThat(guess.sure()).as(text).isTrue();
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			How many bags are left?          | STOCK  | Crochet bag
			குரோஷே பை எத்தனை இருக்கு?         | STOCK  | Crochet bag
			Is my coaster set price okay?    | PRICE  | Coaster set
			கீ செயின் விலை சரியா?              | PRICE  | Key chain
			Profit on key chains this month  | PROFIT | Key chain""")
	void knowsWhichProduct(String text, Topic topic, String product) {
		QuestionRules.Guess guess = QuestionRules.read(text, PRODUCTS);
		assertThat(guess.question().topic()).as(text).isEqualTo(topic);
		assertThat(guess.question().product().getName()).as(text).isEqualTo(product);
	}

	/** Left to the language model, and only a guess or nothing without it. */
	@ParameterizedTest
	@ValueSource(strings = { "Who is the prime minister?", "கையில எவ்வளவு காசு நிக்குது?", "Why is my profit so low?",
			"How can I sell more?", "How much does Revathi owe?",
			"What did my profit and my stock look like?" })
	void isNotSureOfOthers(String text) {
		QuestionRules.Guess guess = QuestionRules.read(text, PRODUCTS);
		assertThat(guess == null || !guess.sure()).as(text).isTrue();
	}

	@Test
	void noticesTimesItCannotAnswerFor() {
		for (String text : List.of("What was my profit last year?", "Sales in October", "போன வருஷம் எவ்வளவு லாபம்",
				"How much did I sell 3 days ago?", "sales in the last 10 days")) {
			assertThat(QuestionRules.read(text, PRODUCTS).question().period()).as(text).isEqualTo(Period.OTHER);
		}
	}

	@Test
	void knowsTheOccasion() {
		assertThat(Occasion.in("பொங்கலுக்கு ஒரு வாழ்த்து")).isEqualTo(Occasion.PONGAL);
		assertThat(Occasion.in("Diwali offer")).isEqualTo(Occasion.DEEPAVALI);
		assertThat(Occasion.in("தமிழ்ப் புத்தாண்டு")).isEqualTo(Occasion.TAMIL_NEW_YEAR);
		assertThat(Occasion.in("Happy New Year")).isEqualTo(Occasion.NEW_YEAR);
		assertThat(Occasion.in("an offer")).isNull();
	}

}
