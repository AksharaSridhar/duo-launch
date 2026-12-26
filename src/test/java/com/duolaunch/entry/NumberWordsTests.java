package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NumberWordsTests {

	@Test
	void readsEnglish() {
		assertThat(NumberWords.toDigits("sold ten murukku")).isEqualTo("sold 10 murukku");
		assertThat(NumberWords.toDigits("two hundred and fifty rupees")).isEqualTo("250 rupees");
		assertThat(NumberWords.toDigits("five thousand two hundred")).isEqualTo("5200");
		assertThat(NumberWords.toDigits("twenty five bags")).isEqualTo("25 bags");
		assertThat(NumberWords.toDigits("hundred pending")).isEqualTo("100 pending");
		assertThat(NumberWords.toDigits("hundred and fifty rupees")).isEqualTo("150 rupees");
		assertThat(NumberWords.toDigits("a hundred rupees")).isEqualTo("100 rupees");
	}

	@Test
	void readsTamil() {
		assertThat(NumberWords.toDigits("ரெண்டு கிலோ")).isEqualTo("2 கிலோ");
		assertThat(NumberWords.toDigits("நூத்தி ஐம்பது ரூபாய்")).isEqualTo("150 ரூபாய்");
		assertThat(NumberWords.toDigits("ஐநூறுக்கு வாங்கினேன்")).isEqualTo("500க்கு வாங்கினேன்");
		assertThat(NumberWords.toDigits("ஆயிரத்துக்கு வித்தேன்")).isEqualTo("1000க்கு வித்தேன்");
		assertThat(NumberWords.toDigits("பத்து பை")).isEqualTo("10 பை");
		assertThat(NumberWords.toDigits("ரெண்டாயிரம் ஐநூறு")).isEqualTo("2500");
		assertThat(NumberWords.toDigits("இருபத்தி அஞ்சு")).isEqualTo("25");
		assertThat(NumberWords.toDigits("pathu murukku")).isEqualTo("10 murukku");
	}

	@Test
	void keepsSeparateNumbersApart() {
		assertThat(NumberWords.toDigits("five six")).isEqualTo("5 6");
		assertThat(NumberWords.toDigits("sold ten murukku and five adhirasam")).isEqualTo("sold 10 murukku and 5 adhirasam");
	}

	@Test
	void readsDozensHalvesAndThousands() {
		assertThat(NumberWords.toDigits("a dozen murukku")).isEqualTo("12 murukku");
		assertThat(NumberWords.toDigits("2 dozen")).isEqualTo("24");
		assertThat(NumberWords.toDigits("half kg")).isEqualTo("0.5 kg");
		assertThat(NumberWords.toDigits("அரை கிலோ")).isEqualTo("0.5 கிலோ");
		assertThat(NumberWords.toDigits("for 2 k")).isEqualTo("for ₹2000");
		assertThat(NumberWords.toDigits("for ₹1.5 k")).isEqualTo("for ₹1500");
		assertThat(NumberWords.toDigits("5 kg")).isEqualTo("5 kg");
	}

}
