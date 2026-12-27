package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.ask.LanguageModel;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:sentences")
class EverydaySentencesTests {

	@Autowired
	private LanguageModel model;

	private static int score(String name, List<EverydaySentences.Sentence> sentences, EntryParser parser) {
		int right = 0;
		for (EverydaySentences.Sentence sentence : sentences) {
			List<DraftEntry> drafts = parser.parse(sentence.said(), EverydaySentences.PRODUCTS);
			List<String> wrong = EverydaySentences.mistakes(sentence, drafts);
			boolean ai = drafts.stream().anyMatch(DraftEntry::ai);
			right += wrong.isEmpty() ? 1 : 0;
			System.out.printf("SCORE %s %s %s %s %s%n", name, wrong.isEmpty() ? "right" : "WRONG", ai ? "AI" : "rules",
					sentence.said(), wrong.isEmpty() ? "" : wrong + " from " + drafts);
		}
		System.out.printf("SCORE %s %d of %d%n", name, right, sentences.size());
		return right;
	}

	/** The rules alone, which is what she gets without internet or credit. */
	@Test
	void theRulesDoNotGetWorse() {
		assertThat(score("rules", EverydaySentences.ALL, new RuleBasedEntryParser())).isGreaterThanOrEqualTo(8);
	}

	/** Uses a little Sarvam credit, so it runs only when asked for: DUO_LIVE_AI=true ./mvnw test -Dtest=EverydaySentencesTests */
	@Test
	@EnabledIfEnvironmentVariable(named = "DUO_LIVE_AI", matches = "true")
	void theModelHelps() {
		EntryParser assisted = new AssistedEntryParser(new RuleBasedEntryParser(), model);
		score("rules-unseen", EverydaySentences.UNSEEN, new RuleBasedEntryParser());
		assertThat(score("live", EverydaySentences.ALL, assisted)).isGreaterThanOrEqualTo(24);
		assertThat(score("live-unseen", EverydaySentences.UNSEEN, assisted)).isGreaterThanOrEqualTo(8);
	}

}
