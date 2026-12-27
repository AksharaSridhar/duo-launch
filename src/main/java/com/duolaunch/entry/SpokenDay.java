package com.duolaunch.entry;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The day she said something happened: "yesterday", "last Monday", "on 20 December", "முந்தாநாள்". Works on text that is
 * already lower case, with number words turned into digits.
 *
 * @param date the day, or null when it could be any of several, as in "last week"
 */
record SpokenDay(LocalDate date) {

	private static final Pattern DAY_BEFORE_YESTERDAY = Pattern.compile("(?:the )?day before yesterday"
			+ "|முந்தா ?(?:நேத்து|நேற்று|நாள்)|(?:munth?a|mundha) ?(?:nethu|naal)\\b");

	private static final Pattern YESTERDAY = Pattern
		.compile("yesterday|\\blast night\\b|நேத்திக்கு|நேத்து|நேற்று|neth?(?:u|iku|ikku)\\b");

	private static final Pattern TODAY = Pattern.compile("today|இன்னைக்கு|இன்னிக்கு|இன்று|innai?kk?u|inniki");

	private static final Pattern DAYS_AGO = Pattern
		.compile("(\\d{1,3}) (?:days? ago|நாள் முன்னாடி|நாள் முன்பு|நாளைக்கு முன்னாடி|naal munnadi)");

	private static final Pattern WEEKS_AGO = Pattern
		.compile("\\b(a|\\d) (?:weeks? ago|வாரத்துக்கு முன்னாடி|வாரம் முன்னாடி|வாரம் முன்பு|vaaram munnadi)");

	/** Any of several days. "Last week's blouse" says which blouse, not when. */
	private static final Pattern SOME_DAY = Pattern.compile("\\b(?:last|past|previous) (?:week|month)\\b(?!['’]s)"
			+ "|\\b(?:the )?other day\\b|(?:போன|கடந்த) (?:வாரம்|மாசம்|மாதம்)|\\bpona (?:vaa?ram|maa?sam)\\b");

	/** A day still to come: "she will pay on Friday", "வெள்ளிக்கிழமை தருவா". */
	private static final Pattern LATER = Pattern.compile("\\b(?:will|by|next|until|till|before|tomorrow|later)\\b|\\bto pay\\b"
			+ "|தருவா|தரேன்|தர்றே|தரும்|தர[ணன]ும்|கொடுப்பா|குடுப்பா|அடுத்த|நாளைக்கு|tharuv|tharen|adutha");

	private static final Map<String, DayOfWeek> WEEKDAYS = new LinkedHashMap<>();
	static {
		String[] names = { "mon,திங்க", "tues,செவ்வா", "wednes,புத", "thurs,வியாழ", "fri,வெள்ளி", "satur,சனி", "sun,ஞாயி" };
		for (int i = 0; i < names.length; i++) {
			for (String name : names[i].split(",")) {
				WEEKDAYS.put(name, DayOfWeek.of(i + 1));
			}
		}
	}

	/** Tamil needs "கிழமை" or "போன" beside the name, as "வெள்ளி" alone is also silver. */
	private static final Pattern WEEKDAY = Pattern.compile("(?:\\b(on|last|this) |^|(?<=\\s)(?=\\S+$))(mon|tues|wednes|thurs|fri|satur|sun)day\\b"
			+ "|(போன |கடந்த )?(திங்க|செவ்வா|புத|வியாழ|வெள்ளி|சனி|ஞாயி)[\\p{L}\\p{M}]* ?கிழமை[\\p{L}\\p{M}]*"
			+ "|(போன |கடந்த )(திங்க|செவ்வா|புத|வியாழ|வெள்ளி|சனி|ஞாயி)[\\p{L}\\p{M}]*");

	private static final List<List<String>> MONTHS = List.of(List.of("jan", "ஜனவரி"), List.of("feb", "பிப்ரவரி"),
			List.of("mar", "மார்ச்"), List.of("apr", "ஏப்ரல்"), List.of("may", "மே"), List.of("jun", "ஜூன்"),
			List.of("jul", "ஜூலை"), List.of("aug", "ஆகஸ்ட்"), List.of("sep", "செப்டம்பர்"), List.of("oct", "அக்டோபர்"),
			List.of("nov", "நவம்பர்"), List.of("dec", "டிசம்பர்"));

	private static final String MONTH = "(jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|june?|july?|aug(?:ust)?"
			+ "|sept?(?:ember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?|ஜனவரி|பிப்ரவரி|மார்ச்|ஏப்ரல்|மே|ஜூன்|ஜூலை|ஆகஸ்ட்"
			+ "|செப்டம்பர்|அக்டோபர்|நவம்பர்|டிசம்பர்)(?![\\p{L}\\p{M}])";

	private static final String NTH = "(?<![\\d.₹])(\\d{1,2})(?![\\d.])(?: ?(?:st|nd|rd|th)\\b)?";

	private static final String THETHI = "(?:-? ?(?:ஆம்|ம்))?(?: ?(?:தேதி|தேதிக்கு|thethi|thedhi))";

	/** "May 5 bags" on its own is no date. "20 december", "december 20", "டிசம்பர் 20-ம் தேதி", "20-ம் தேதி", "on the 20th". */
	private static final Pattern CALENDAR = Pattern.compile("(?:\\bon )?(?:the )?" + NTH + "(?: of)? " + MONTH
			+ "|(?:\\bon |(?!may \\d+ \\p{L}))(?<![\\p{L}\\p{M}])" + MONTH + " " + NTH + "(?:" + THETHI + ")?"
			+ "|" + NTH + THETHI + "(?![\\p{L}\\p{M}])"
			+ "|\\bon (?:the )?(\\d{1,2}) ?(?:st|nd|rd|th)\\b");

	/** The day named in this part of what she said, or null when she named none that is past. */
	static SpokenDay in(String clause, LocalDate today) {
		if (SOME_DAY.matcher(clause).find() && !LATER.matcher(clause).find()) {
			return new SpokenDay(null);
		}
		Matcher days = DAYS_AGO.matcher(clause);
		if (days.find()) {
			return new SpokenDay(today.minusDays(Integer.parseInt(days.group(1))));
		}
		Matcher weeks = WEEKS_AGO.matcher(clause);
		if (weeks.find()) {
			return new SpokenDay(today.minusWeeks(weeks.group(1).equals("a") ? 1 : Integer.parseInt(weeks.group(1))));
		}
		if (DAY_BEFORE_YESTERDAY.matcher(clause).find()) {
			return new SpokenDay(today.minusDays(2));
		}
		if (YESTERDAY.matcher(clause).find()) {
			return new SpokenDay(today.minusDays(1));
		}
		if (TODAY.matcher(clause).find()) {
			return new SpokenDay(today);
		}
		if (LATER.matcher(clause).find()) {
			return null;
		}
		LocalDate date = onCalendar(clause, today);
		return date != null ? new SpokenDay(date) : onWeekday(clause, today);
	}

	/** What she said without its days, so "20 December" isn't taken for a count of 20. */
	static String without(String clause) {
		String rest = clause;
		for (Pattern day : List.of(DAYS_AGO, WEEKS_AGO, SOME_DAY, DAY_BEFORE_YESTERDAY, YESTERDAY, TODAY, CALENDAR, WEEKDAY)) {
			rest = day.matcher(rest).replaceAll(" ");
		}
		return rest.replaceAll("\\s+", " ").strip();
	}

	/** The last time that date came round. */
	private static LocalDate onCalendar(String clause, LocalDate today) {
		Matcher said = CALENDAR.matcher(clause);
		if (!said.find()) {
			return null;
		}
		String day = first(said, 1, 4, 5, 6);
		String name = first(said, 2, 3);
		try {
			if (name == null) {
				int nth = Integer.parseInt(day);
				return today.minusMonths(nth > today.getDayOfMonth() ? 1 : 0).withDayOfMonth(nth);
			}
			int month = 1;
			while (MONTHS.get(month - 1).stream().noneMatch(name::startsWith)) {
				month++;
			}
			LocalDate date = LocalDate.of(today.getYear(), month, Integer.parseInt(day));
			return date.isAfter(today) ? date.minusYears(1) : date;
		}
		catch (DateTimeException noSuchDay) {
			return null;
		}
	}

	/** "On Monday" said on a Monday is today, and "last Monday" is a week ago. */
	private static SpokenDay onWeekday(String clause, LocalDate today) {
		Matcher said = WEEKDAY.matcher(clause);
		if (!said.find()) {
			return null;
		}
		boolean last = "last".equals(said.group(1)) || said.group(3) != null || said.group(5) != null;
		DayOfWeek day = WEEKDAYS.get(first(said, 2, 4, 6));
		LocalDate date = today;
		while (date.getDayOfWeek() != day || last && date.equals(today)) {
			date = date.minusDays(1);
		}
		return new SpokenDay(date);
	}

	private static String first(Matcher match, int... groups) {
		for (int group : groups) {
			if (match.group(group) != null) {
				return match.group(group);
			}
		}
		return null;
	}

}
