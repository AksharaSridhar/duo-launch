package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CustomerNamesTests {

	@ParameterizedTest
	@CsvSource({ "Devi,தேவி", "Priya,பிரியா", "Priya,ப்ரியா", "Lakshmi,லக்ஷ்மி", "Lakshmi,லட்சுமி", "Laxmi,லக்ஷ்மி",
			"Aishwarya,ஐஸ்வர்யா", "Kavya,காவ்யா", "Kavya,காவியா", "Meenakshi,மீனாட்சி", "Meena,மீனா", "Geetha,கீதா",
			"Gita,கீதா", "Saraswathi,சரஸ்வதி", "Chitra,சித்ரா", "Shanthi,சாந்தி", "Kavitha,கவிதா", "Anjali,அஞ்சலி",
			"Vetri,வெற்றி", "Mahesh,மகேஷ்", "Harini,ஹரிணி", "Sudha,சுதா", "Seetha,சீதா", "Tamizh,தமிழ்",
			"Devi akka,தேவி அக்கா", "Bhuvana,புவனா", "Vijay,விஜய்", "Padma,பத்மா", "Selvi,செல்வி" })
	void matchesTheSameNameInBothAlphabets(String english, String tamil) {
		CustomerNames names = new CustomerNames();
		assertThat(names.key(tamil)).isEqualTo(names.key(english));
		CustomerNames tamilFirst = new CustomerNames();
		String key = tamilFirst.key(tamil);
		assertThat(tamilFirst.key("  " + english.toUpperCase() + " ")).isEqualTo(key);
	}

	@ParameterizedTest
	@CsvSource({ "Sudha,சீதா", "Devi,தேவா", "Mala,மலர்", "Rani,ரமணி", "Mary,மாரி", "Priya,பிரேமா", "Kavitha,காவ்யா",
			"Devi,தேவி அக்கா", "Latha,Lata", "Devi,Deevi", "மாலா,மலா" })
	void keepsDifferentPeopleApart(String one, String other) {
		CustomerNames names = new CustomerNames();
		assertThat(names.key(one)).isNotEqualTo(names.key(other));
	}

	@Test
	void aLaterNameNeverChangesWhoAnEarlierOneIs() {
		CustomerNames names = new CustomerNames();
		String latha = names.key("Latha");
		assertThat(names.key("லதா")).isEqualTo(latha);
		assertThat(names.key("Lata")).isNotEqualTo(latha);
		assertThat(names.key("லதா")).isEqualTo(latha);

		// Two people it could be, so it isn't guessed.
		CustomerNames unsure = new CustomerNames();
		unsure.key("Latha");
		unsure.key("Lata");
		assertThat(unsure.key("லதா")).isEqualTo("லதா");
	}

}
