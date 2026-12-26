package com.duolaunch.ask;

import java.util.Arrays;
import java.util.regex.Pattern;

/** Days she may want to greet her customers on, with the greeting used when no message can be drafted. */
enum Occasion {

	// Before New Year, whose words are part of its name.
	TAMIL_NEW_YEAR("Tamil New Year", "தமிழ்ப் புத்தாண்டு", "Happy Tamil New Year!", "இனிய தமிழ்ப் புத்தாண்டு நல்வாழ்த்துகள்!",
			"tamil new year|tamil puth|தமிழ்ப்? ?புத்தாண்டு|சித்திரை|chithirai"),

	NEW_YEAR("New Year", "புத்தாண்டு", "Happy New Year!", "இனிய புத்தாண்டு நல்வாழ்த்துகள்!",
			"new year|புத்தாண்டு|நியூ ?இயர்|puthandu|puththandu"),

	PONGAL("Pongal", "பொங்கல்", "Happy Pongal!", "இனிய பொங்கல் நல்வாழ்த்துகள்!", "pongal|பொங்கல"),

	RAMZAN("Ramzan (Eid)", "ரம்ஜான்", "Eid Mubarak!", "இனிய ரம்ஜான் நல்வாழ்த்துகள்!", "ramzan|ramadan|\\beid\\b|ரம்ஜான|ரமலான|ரமழான"),

	NAVARATRI("Navaratri", "நவராத்திரி", "Happy Navaratri!", "இனிய நவராத்திரி நல்வாழ்த்துகள்!",
			"nava?rath?ri|\\bgolu\\b|நவராத்திரி|கொலு"),

	DEEPAVALI("Deepavali", "தீபாவளி", "Happy Deepavali!", "இனிய தீபாவளி நல்வாழ்த்துகள்!", "deepa?vali|diwali|தீபாவளி"),

	CHRISTMAS("Christmas", "கிறிஸ்துமஸ்", "Merry Christmas!", "இனிய கிறிஸ்துமஸ் நல்வாழ்த்துகள்!",
			"christmas|x-?mas|கிறிஸ்துமஸ|கிறிஸ்மஸ");

	final String en;

	final String ta;

	final String wishEn;

	final String wishTa;

	private final Pattern said;

	Occasion(String en, String ta, String wishEn, String wishTa, String said) {
		this.en = en;
		this.ta = ta;
		this.wishEn = wishEn;
		this.wishTa = wishTa;
		this.said = Pattern.compile(said, Pattern.CASE_INSENSITIVE);
	}

	/** The one named in what she said, or null. */
	static Occasion in(String text) {
		return Arrays.stream(values()).filter(occasion -> occasion.said.matcher(text).find()).findFirst().orElse(null);
	}

}
