package com.duolaunch.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.pricing.PriceAdvice.Level;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PriceAdviceTests {

	@Test
	void needsTheCost() {
		PriceAdvice advice = advice("80", "0", null);
		assertThat(advice.level()).isEqualTo(Level.NO_COST);
		assertThat(advice.aim()).isNull();
	}

	@Test
	void warnsWhenSheEarnsNothing() {
		PriceAdvice losing = advice("90", "100", null);
		assertThat(losing.level()).isEqualTo(Level.LOSS);
		assertThat(losing.loss()).isEqualByComparingTo("10");
		assertThat(losing.keeps()).isZero();
		assertThat(losing.aim()).isEqualByComparingTo("145");
		assertThat(losing.profitAtAim()).isEqualByComparingTo("45");

		assertThat(advice("100", "100", null).level()).isEqualTo(Level.LOSS);
		assertThat(advice("100", "100", null).loss()).isZero();
		assertThat(advice("0", "100", null).level()).isEqualTo(Level.LOSS);
	}

	@Test
	void suggestsAPriceWhenSheKeepsTooLittle() {
		PriceAdvice thin = advice("250", "200", null);
		assertThat(thin.level()).isEqualTo(Level.THIN);
		assertThat(thin.keeps()).isEqualByComparingTo("20");
		assertThat(thin.aim()).isEqualByComparingTo("290");
		assertThat(thin.profitAtAim()).isEqualByComparingTo("90");
	}

	@Test
	void isGoodFromThirtyInAHundred() {
		assertThat(advice("100", "70", null).level()).isEqualTo(Level.GOOD);
		assertThat(advice("100", "70.01", null).level()).isEqualTo(Level.THIN);
		assertThat(advice("450", "150", null).aim()).isEqualByComparingTo("220");
	}

	@Test
	void theSuggestedPriceIsAlwaysGoodEnough() {
		for (String cost : new String[] { "0.01", "1", "18", "34.99", "99.5", "139", "140.01", "1399", "1401", "76543.21" }) {
			BigDecimal aim = advice("1", cost, null).aim();
			assertThat(advice(aim.toPlainString(), cost, null).level()).as(cost).isEqualTo(Level.GOOD);
		}
	}

	@Test
	void noticesWhenSheSellsForLessThanHerPrice() {
		PriceAdvice low = advice("450", "150", "180");
		assertThat(low.level()).isEqualTo(Level.SOLD_LOW);
		assertThat(low.soldFor()).isEqualByComparingTo("180");
		assertThat(advice("450", "150", "190.74").soldFor()).isEqualByComparingTo("191");
		assertThat(low.keeps()).isEqualByComparingTo("16");
		assertThat(low.loss()).isZero();
		assertThat(advice("450", "150", "120").loss()).isEqualByComparingTo("30");
		// A small discount that still earns enough is fine.
		assertThat(advice("450", "150", "400").level()).isEqualTo(Level.GOOD);
		// Her own price is the first thing to put right.
		assertThat(advice("180", "150", "160").level()).isEqualTo(Level.THIN);
	}

	private static PriceAdvice advice(String price, String cost, String average) {
		return PriceAdvice.of(1L, new BigDecimal(price), new BigDecimal(cost),
				average == null ? null : new BigDecimal(average));
	}

}
