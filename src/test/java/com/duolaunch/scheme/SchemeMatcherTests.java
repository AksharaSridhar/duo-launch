package com.duolaunch.scheme;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.scheme.SchemeMatcher.Answers;
import com.duolaunch.scheme.SchemeMatcher.Fit;
import com.duolaunch.scheme.SchemeMatcher.Match;
import com.duolaunch.scheme.SchemeMatcher.Need;
import com.duolaunch.scheme.SchemeMatcher.Work;
import org.junit.jupiter.api.Test;

class SchemeMatcherTests {

	@Test
	void tweesIsOnlyForNewBusinesses() {
		assertThat(find("TWEES", new Answers(30, true, false, Work.OTHER, false, false, Need.UPTO_10L)).fit())
			.isEqualTo(Fit.LIKELY);
		Match running = find("TWEES", new Answers(30, true, true, Work.OTHER, false, false, Need.UPTO_10L));
		assertThat(running.fit()).isEqualTo(Fit.NO);
		assertThat(running.reasons()).containsExactly("onlyNew");
	}

	@Test
	void tweesChecksAgeHomeEarlierSubsidyAndCost() {
		assertThat(find("TWEES", new Answers(55, true, false, Work.OTHER, false, false, Need.UPTO_3L)).fit())
			.isEqualTo(Fit.LIKELY);
		assertThat(find("TWEES", new Answers(56, false, false, Work.OTHER, false, true, Need.OVER_10L)).reasons())
			.containsExactly("age18to55", "tamilNaduOnly", "noOtherSubsidy", "projectOver10L");
	}

	@Test
	void kktIsForListedTradesAboveThirtyFiveWithExperience() {
		assertThat(find("KKT", new Answers(36, true, true, Work.LISTED, true, false, Need.UPTO_3L)).fit())
			.isEqualTo(Fit.LIKELY);
		assertThat(find("KKT", new Answers(35, true, true, Work.LISTED, false, false, Need.UPTO_3L)).reasons())
			.containsExactly("ageOver35", "fiveYearsNeeded");
		assertThat(find("KKT", new Answers(40, true, true, Work.FOOD, true, false, Need.UPTO_3L)).reasons())
			.containsExactly("tradeNotListed");
	}

	@Test
	void crochetIsNotNamedInKktSoSheShouldAsk() {
		Match kkt = find("KKT", new Answers(40, true, true, Work.CROCHET, true, false, Need.UPTO_3L));
		assertThat(kkt.fit()).isEqualTo(Fit.ASK);
		assertThat(kkt.reasons()).containsExactly("crochetAsk");
	}

	@Test
	void mudraFitsARunningBusinessAndPmfmeShowsOnlyForFood() {
		Answers crochet = new Answers(30, true, true, Work.CROCHET, false, false, Need.UPTO_50K);
		assertThat(SchemeMatcher.match(crochet)).extracting(Match::scheme).containsExactly("MUDRA", "KKT", "TWEES");
		assertThat(find("MUDRA", crochet).fit()).isEqualTo(Fit.LIKELY);
		// Never shown as open: its approval ended on 30 September 2026.
		assertThat(find("PMFME", new Answers(30, true, true, Work.FOOD, false, false, Need.UPTO_3L)).fit())
			.isEqualTo(Fit.ASK);
	}

	private static Match find(String scheme, Answers answers) {
		return SchemeMatcher.match(answers).stream().filter(match -> match.scheme().equals(scheme)).findFirst().orElseThrow();
	}

}
