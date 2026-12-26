package com.duolaunch.ask;

import com.duolaunch.entry.WeekInWords;
import java.util.ArrayList;
import java.util.List;

/**
 * An answer in both languages, so the page can switch. The words to read aloud name no customers, as they are sent
 * to the speech service.
 *
 * @param go the page or window that helps with this, or null
 */
record Answer(Topic topic, Period period, Long productId, String customer, Occasion occasion, String en, String ta,
		String enAloud, String taAloud, String go, boolean ai) {

	/** Collects the sentences of an answer. */
	static final class Words {

		private final List<String> en = new ArrayList<>();

		private final List<String> ta = new ArrayList<>();

		private final List<String> enAloud = new ArrayList<>();

		private final List<String> taAloud = new ArrayList<>();

		private String go;

		Words say(String english, String tamil) {
			return say(english, tamil, english, tamil);
		}

		Words say(String english, String tamil, String englishAloud, String tamilAloud) {
			en.add(english);
			ta.add(tamil);
			enAloud.add(englishAloud);
			taAloud.add(tamilAloud);
			return this;
		}

		Words go(String page) {
			go = page;
			return this;
		}

		Answer to(Question question, Occasion occasion, boolean ai) {
			return new Answer(question.topic(), question.period(),
					question.product() == null ? null : question.product().getId(), question.customer(), occasion,
					String.join(" ", en), String.join(" ", ta), String.join(" ", enAloud),
					WeekInWords.aloud(String.join(" ", taAloud)), go, ai);
		}

	}

}
