package com.duolaunch.entry;

public enum EntryType {

	/** Sold to a customer: money in, stock down. */
	SALE,
	/** Bought ingredients or paid for something: money out. */
	PURCHASE,
	/** Made a batch: stock up. */
	MADE,
	/** A customer paid money she owed for an earlier sale. Not a new sale, so it isn't counted as one. */
	PAYMENT,
	/** A customer brought back something she had sold: taken off her sales, and back in stock unless it is spoilt. */
	RETURN

}
