package com.duolaunch.ask;

/** What she can ask about. The descriptions tell the chat model which is which. */
enum Topic {

	PROFIT("profit or loss"),

	SALES("how much was sold"),

	SPENDING("what she spent"),

	LEFT_OVER("sales less spending, the money she has left"),

	OWED("money her customers still owe her"),

	I_OWE("money she owes someone else, such as a shop or a lender"),

	BEST_SELLER("what sells most, or doesn't sell"),

	STOCK("how many of something are left"),

	LOW_STOCK("what is running out"),

	PRICE("whether a price is right, what to charge, giving a discount"),

	MAKE_MORE("what to make next or make more of"),

	SCHEMES("government schemes, help or subsidies"),

	LOAN("a bank loan, or papers for a bank"),

	MESSAGE("she wants an offer, greeting or advertisement written for customers"),

	RECORD("she is telling you about a sale, purchase, payment or something made, not asking"),

	HELP("a greeting, or what this app can do"),

	OTHER("anything else, such as general knowledge, health, or business advice not listed here");

	final String about;

	Topic(String about) {
		this.about = about;
	}

}
