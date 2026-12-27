package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SpokenDayTests {

	/** A Sunday. */
	private static final LocalDate TODAY = LocalDate.of(2026, 12, 27);

	@Test
	void knowsTheDaysSheNames() {
		is("sold 2 bags last monday", 21);
		is("on friday sold 2 bags", 25);
		is("sold 2 bags on sunday", 27);
		is("sold 2 bags last sunday", 20);
		is("திங்கட்கிழமை 2 பை வித்தேன்", 21);
		is("போன வெள்ளி 2 பை வித்தேன்", 25);
		is("ஞாயிற்றுக்கிழமை 2 பை வித்தேன்", 27);
		is("முந்தாநாள் 2 தொப்பி வித்தேன்", 25);
		is("sold 2 bags on 20 december", 20);
		is("sold 2 bags on december 20 th", 20);
		is("sold 2 bags on the 20 th", 20);
		is("டிசம்பர் 20-ம் தேதி 2 பை வித்தேன்", 20);
		is("20-ம் தேதி 2 பை வித்தேன்", 20);
		is("sold 2 bags 10 days ago", 17);
		is("sold 2 bags a week ago", 20);
		assertThat(SpokenDay.in("sold 2 bags on 28 november", TODAY).date()).isEqualTo(LocalDate.of(2026, 11, 28));
		assertThat(SpokenDay.in("sold 2 bags on 30 december", TODAY).date()).isEqualTo(LocalDate.of(2025, 12, 30));
	}

	@Test
	void asksWhenItCouldBeAnyOfSeveral() {
		for (String said : new String[] { "last week sold 4 bags", "போன வாரம் 4 பை வித்தேன்", "sold 4 bags the other day" }) {
			assertThat(SpokenDay.in(said, TODAY)).as(said).isEqualTo(new SpokenDay(null));
		}
		assertThat(SpokenDay.in("finished last week's blouse", TODAY)).isNull();
	}

	@Test
	void leavesDaysToComeAndOtherWordsAlone() {
		for (String said : new String[] { "she will pay on friday", "வெள்ளிக்கிழமை தருவா", "2 வெள்ளி கொலுசு வித்தேன்",
				"sold 2 bags for 20", "may 5 bags" }) {
			assertThat(SpokenDay.in(said, TODAY)).as(said).isNull();
		}
		assertThat(SpokenDay.without("sold 2 bags on 20 december")).isEqualTo("sold 2 bags");
		assertThat(SpokenDay.without("2 வெள்ளி கொலுசு வித்தேன்")).isEqualTo("2 வெள்ளி கொலுசு வித்தேன்");
	}

	private static void is(String said, int december) {
		assertThat(SpokenDay.in(said, TODAY)).as(said).isEqualTo(new SpokenDay(LocalDate.of(2026, 12, december)));
	}

}
