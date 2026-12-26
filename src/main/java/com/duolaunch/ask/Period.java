package com.duolaunch.ask;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** The days a question is about. The week is the last seven days, as on the This week page. */
enum Period {

	TODAY, YESTERDAY, WEEK, LAST_WEEK, MONTH, LAST_MONTH,

	/** She named no time. */
	NONE,

	/** She named a time the app can't answer for, such as a year. */
	OTHER;

	private static final DateTimeFormatter ENGLISH = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH);

	private static final DateTimeFormatter TAMIL = DateTimeFormatter.ofPattern("d MMMM", Locale.of("ta"));

	LocalDate from(LocalDate today) {
		return switch (this) {
			case TODAY -> today;
			case YESTERDAY -> today.minusDays(1);
			case LAST_WEEK -> today.minusDays(13);
			case MONTH -> today.withDayOfMonth(1);
			case LAST_MONTH -> today.withDayOfMonth(1).minusMonths(1);
			case WEEK, NONE, OTHER -> today.minusDays(6);
		};
	}

	LocalDate to(LocalDate today) {
		return switch (this) {
			case YESTERDAY -> today.minusDays(1);
			case LAST_WEEK -> today.minusDays(7);
			case LAST_MONTH -> today.withDayOfMonth(1).minusDays(1);
			case TODAY, WEEK, MONTH, NONE, OTHER -> today;
		};
	}

	/** Starts an English sentence. */
	String en(LocalDate today) {
		return switch (this) {
			case TODAY -> "Today";
			case YESTERDAY -> "Yesterday";
			case LAST_WEEK -> "Last week, from %s to %s".formatted(ENGLISH.format(from(today)), ENGLISH.format(to(today)));
			case MONTH -> "This month so far";
			case LAST_MONTH -> "Last month";
			case WEEK, NONE, OTHER -> "In the last 7 days";
		};
	}

	/** Starts a Tamil sentence. */
	String ta(LocalDate today) {
		return switch (this) {
			case TODAY -> "இன்று";
			case YESTERDAY -> "நேற்று";
			case LAST_WEEK -> "போன வாரம், %s முதல் %s வரை,".formatted(TAMIL.format(from(today)), TAMIL.format(to(today)));
			case MONTH -> "இந்த மாதம் இதுவரை";
			case LAST_MONTH -> "போன மாதம்";
			case WEEK, NONE, OTHER -> "கடந்த 7 நாட்களில்";
		};
	}

}
