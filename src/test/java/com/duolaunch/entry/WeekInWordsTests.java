package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.entry.EntryService.Seller;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class WeekInWordsTests {

	@Test
	void saysNothingWasSold() {
		assertThat(week("0", "500", "300", "0").en())
			.isEqualTo("In the last 7 days, no sales were recorded. You spent ₹300.");
		assertThat(week("0", "500", "300", "0").ta())
			.isEqualTo("கடந்த 7 நாட்களில் விற்பனை எதுவும் பதிவாகவில்லை. ₹300 செலவு செய்தீர்கள்.");
	}

	@Test
	void saysWhenItWentBadly() {
		WeekInWords words = week("800", "1000", "950", "-50");
		assertThat(words.en()).contains("That is 20% less than the week before.",
				"You spent ₹950, which is ₹150 more than you sold.",
				"What you sold cost ₹50 more to make than you sold it for.");
		assertThat(words.ta()).contains("20 சதவீதம் குறைவு", "விற்பனையைவிட ₹150 அதிகம்", "₹50 நஷ்டம்");
	}

	@Test
	void leavesOutWhatIsZero() {
		assertThat(week("500", "0", "0", "0").en()).isEqualTo("In the last 7 days, you sold things worth ₹500.");
		assertThat(week("1000", "1001", "1000", "0").en()).contains("about the same as the week before",
				"You spent the same amount.");
	}

	@Test
	void usesTheEnglishNameWhenThereIsNoTamilOne() {
		WeekInWords words = WeekInWords.of(new BigDecimal("90"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
				BigDecimal.ZERO, BigDecimal.ZERO,
				List.of(new Seller(1L, "Coaster", new BigDecimal("1.500"), new BigDecimal("90"))), List.of());
		assertThat(words.ta()).endsWith("அதிகம் விற்ற பொருள் Coaster. 1.5 விற்று ₹90 வந்தது.");
	}

	/** Sarvam reads "₹" as "rupees" even in Tamil. */
	@Test
	void saysRupeesInTamil() {
		assertThat(week("4730", "0", "2120.50", "0").taAloud()).isEqualTo("கடந்த 7 நாட்களில் 4,730 ரூபாய்க்கு விற்றிருக்கிறீர்கள்."
				+ " 2,120 ரூபாய் 50 பைசா செலவு செய்தீர்கள். மீதி 2,609 ரூபாய் 50 பைசா இருக்கிறது.");
		assertThat(WeekInWords.aloud("₹99.05-க்கு")).isEqualTo("99 ரூபாய் 5 பைசாவுக்கு");
	}

	@Test
	void writesRupeesTheIndianWay() {
		assertThat(WeekInWords.rupees(new BigDecimal("950"))).isEqualTo("₹950");
		assertThat(WeekInWords.rupees(new BigDecimal("3200.00"))).isEqualTo("₹3,200");
		assertThat(WeekInWords.rupees(new BigDecimal("123456.5"))).isEqualTo("₹1,23,456.50");
		assertThat(WeekInWords.rupees(new BigDecimal("12345678"))).isEqualTo("₹1,23,45,678");
	}

	private static WeekInWords week(String sales, String before, String spending, String profit) {
		return WeekInWords.of(new BigDecimal(sales), BigDecimal.ZERO, new BigDecimal(before), new BigDecimal(spending),
				new BigDecimal(profit), BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of());
	}

}
