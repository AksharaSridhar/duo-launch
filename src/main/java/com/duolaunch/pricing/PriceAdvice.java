package com.duolaunch.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Whether a product earns her enough. The aim is to keep at least ₹30 of every ₹100 she sells for. That is a rule
 * of thumb, not an official figure, and the page says so.
 *
 * @param keeps how many rupees of every ₹100 she keeps, at her price or at what she really sells for
 * @param soldFor what one has really sold for lately, when that is what earns too little
 * @param loss what she loses on each one, when she does
 * @param aim the lowest price that keeps enough, rounded up to a price people use
 * @param profitAtAim what each one would earn at that price
 */
public record PriceAdvice(Long productId, Level level, BigDecimal keeps, BigDecimal soldFor, BigDecimal loss,
		BigDecimal aim, BigDecimal profitAtAim) {

	public enum Level {

		/** Without a cost there is nothing to work out. */
		NO_COST,

		/** Her price only covers the cost, or not even that. */
		LOSS,

		/** She earns something, but keeps too little. */
		THIN,

		/** Her price is fine, but lately she has sold for much less. */
		SOLD_LOW,

		GOOD

	}

	static final BigDecimal KEEP = BigDecimal.valueOf(30);

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	/** @param average what one has sold for lately, or null when none were sold */
	public static PriceAdvice of(Long productId, BigDecimal price, BigDecimal cost, BigDecimal average) {
		if (cost.signum() <= 0) {
			return new PriceAdvice(productId, Level.NO_COST, null, null, null, null, null);
		}
		BigDecimal aim = roundUp(cost.multiply(HUNDRED).divide(HUNDRED.subtract(KEEP), 2, RoundingMode.UP));
		Level level = level(price, cost);
		BigDecimal soldFor = null;
		BigDecimal used = price;
		if (level == Level.GOOD && average != null && level(average, cost) != Level.GOOD) {
			level = Level.SOLD_LOW;
			// "About ₹191" is easier to take in than ₹190.74.
			soldFor = average.compareTo(BigDecimal.TEN) < 0 ? average : average.setScale(0, RoundingMode.HALF_UP);
			used = average;
		}
		BigDecimal profit = used.subtract(cost);
		BigDecimal keeps = profit.signum() <= 0 ? BigDecimal.ZERO
				: profit.multiply(HUNDRED).divide(used, 0, RoundingMode.DOWN);
		return new PriceAdvice(productId, level, keeps, soldFor, profit.negate().max(BigDecimal.ZERO), aim,
				aim.subtract(cost));
	}

	private static Level level(BigDecimal price, BigDecimal cost) {
		if (price.compareTo(cost) <= 0) {
			return Level.LOSS;
		}
		BigDecimal profit = price.subtract(cost);
		return profit.multiply(HUNDRED).compareTo(price.multiply(KEEP)) >= 0 ? Level.GOOD : Level.THIN;
	}

	/** Up to the next ₹1, ₹5, ₹10 or ₹50, so it is a price she could write on a label. */
	private static BigDecimal roundUp(BigDecimal amount) {
		int step = amount.intValue() < 50 ? 1 : amount.intValue() < 200 ? 5 : amount.intValue() < 2000 ? 10 : 50;
		BigDecimal by = BigDecimal.valueOf(step);
		return amount.divide(by, 0, RoundingMode.CEILING).multiply(by);
	}

}
