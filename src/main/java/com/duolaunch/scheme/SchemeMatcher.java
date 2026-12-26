package com.duolaunch.scheme;

import java.util.ArrayList;
import java.util.List;

/**
 * Says which government schemes are worth her time, and why. The rules were checked against these pages on
 * 26 December 2026; check them again before changing {@code schemesChecked} in app.js.
 * <ul>
 * <li>TWEES: msmeonline.tn.gov.in/twees (eligibility page and FAQ; question 5 says only new units)</li>
 * <li>KKT: msmeonline.tn.gov.in/kkt (eligibility page and its list of 25 trades). The ₹3 lakh loan limit is from
 * news reports of the launch, not from that page.</li>
 * <li>Mudra: financialservices.gov.in/pradhan-mantri-mudra-yojana-pmmy</li>
 * <li>PMFME: news reports say it was approved until 30 September 2026. Its official page showed no details, and no
 * extension could be found.</li>
 * </ul>
 * It only guides her. The District Industries Centre or the bank decides.
 */
final class SchemeMatcher {

	/** {@code LISTED} is any of the 25 KKT trades. Crochet isn't named there, though weaving and embroidery is. */
	enum Work {

		LISTED, CROCHET, FOOD, OTHER

	}

	enum Need {

		UPTO_50K, UPTO_3L, UPTO_10L, OVER_10L

	}

	enum Fit {

		LIKELY, ASK, NO

	}

	record Answers(int age, boolean livesInTamilNadu, boolean running, Work work, boolean fiveYears,
			boolean hadSubsidy, Need need) {
	}

	/** {@code reasons} are keys for the page's words: what rules her out, or what she must ask about. */
	record Match(String scheme, Fit fit, List<String> reasons) {
	}

	private SchemeMatcher() {
	}

	/** Best matches first. */
	static List<Match> match(Answers answers) {
		List<Match> matches = new ArrayList<>(List.of(kkt(answers), twees(answers), mudra(answers)));
		if (answers.work() == Work.FOOD) {
			matches.add(new Match("PMFME", Fit.ASK, List.of("pmfmeEnded")));
		}
		matches.sort((a, b) -> a.fit().compareTo(b.fit()));
		return matches;
	}

	private static Match twees(Answers answers) {
		List<String> no = new ArrayList<>();
		addIf(no, answers.running(), "onlyNew");
		addIf(no, answers.age() < 18 || answers.age() > 55, "age18to55");
		addIf(no, !answers.livesInTamilNadu(), "tamilNaduOnly");
		addIf(no, answers.hadSubsidy(), "noOtherSubsidy");
		addIf(no, answers.need() == Need.OVER_10L, "projectOver10L");
		return result("TWEES", no, List.of());
	}

	private static Match kkt(Answers answers) {
		List<String> no = new ArrayList<>();
		addIf(no, answers.work() == Work.FOOD || answers.work() == Work.OTHER, "tradeNotListed");
		addIf(no, answers.age() <= 35, "ageOver35");
		addIf(no, !answers.fiveYears(), "fiveYearsNeeded");
		addIf(no, !answers.livesInTamilNadu(), "tamilNaduOnly");
		List<String> ask = new ArrayList<>();
		addIf(ask, answers.work() == Work.CROCHET, "crochetAsk");
		addIf(ask, answers.hadSubsidy(), "subsidyRepaid");
		addIf(ask, answers.need() == Need.UPTO_10L || answers.need() == Need.OVER_10L, "kktOver3L");
		return result("KKT", no, ask);
	}

	private static Match mudra(Answers answers) {
		List<String> ask = new ArrayList<>();
		addIf(ask, answers.need() == Need.OVER_10L, "mudraOver10L");
		return result("MUDRA", List.of(), ask);
	}

	private static Match result(String scheme, List<String> no, List<String> ask) {
		if (!no.isEmpty()) {
			return new Match(scheme, Fit.NO, no);
		}
		return new Match(scheme, ask.isEmpty() ? Fit.LIKELY : Fit.ASK, ask);
	}

	private static void addIf(List<String> reasons, boolean applies, String reason) {
		if (applies) {
			reasons.add(reason);
		}
	}

}
