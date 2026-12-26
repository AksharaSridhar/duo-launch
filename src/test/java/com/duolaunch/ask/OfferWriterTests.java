package com.duolaunch.ask;

import static org.assertj.core.api.Assertions.assertThat;

import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OfferWriterTests {

	private static final Product BAG = new Product(null, "Crochet bag", "குரோஷே பை", new BigDecimal("1450.00"),
			BigDecimal.TEN, BigDecimal.ONE);

	private final List<String> asked = new ArrayList<>();

	private OfferWriter.Draft write(Product product, Occasion occasion, String offer, boolean tamil, String... drafts) {
		Iterator<String> replies = Arrays.asList(drafts).iterator();
		LanguageModel model = (instructions, message, shape) -> {
			asked.add(instructions + message);
			return replies.hasNext() ? Optional.of(replies.next()) : Optional.empty();
		};
		return new OfferWriter(model).write(product, occasion, offer == null ? null : new BigDecimal(offer), "Kavya Crochet",
				tamil);
	}

	@Test
	void keepsADraftWithOnlyHerPrices() {
		OfferWriter.Draft draft = write(BAG, Occasion.PONGAL, "1400", false,
				"Happy Pongal!\n\nThis crochet bag is usually ₹1,450, now ₹1,400.");
		assertThat(draft.ai()).isTrue();
		assertThat(draft.text()).isEqualTo("Happy Pongal!\nThis crochet bag is usually ₹1,450, now ₹1,400.\nKavya Crochet");
		// Her business isn't named to the model.
		assertThat(asked).hasSize(1).noneMatch(text -> text.contains("Kavya"));
	}

	@Test
	void throwsAwayPricesAndPromisesSheDidNotGive() {
		assertThat(write(BAG, null, null, false, "Only ₹1,300 now!", "Our new bag is ₹1,450", "The crochet bag is ₹1,450.").text())
			.startsWith("The crochet bag is ₹1,450.");
		assertThat(asked).hasSize(3);
		assertThat(asked.get(1)).contains("it said \"1,300\"");
		assertThat(asked.get(2)).contains("it said \"new\"");
		for (String draft : List.of("A bag for ₹1,450 with free delivery", "A lovely bag for you", "₹1,450, limited stock", "Very soft and safe, ₹1,450",
				"விலை ₹1,450")) {
			OfferWriter.Draft plain = write(BAG, null, null, false, draft, draft, draft, draft);
			assertThat(plain.ai()).as(draft).isFalse();
			assertThat(plain.text()).as(draft)
				.isEqualTo("Hello!\nCrochet bag, for ₹1,450.\nPlease message me if you would like one.\nKavya Crochet");
		}
		assertThat(write(null, Occasion.CHRISTMAS, null, false, "Merry Christmas! All bags ₹100").ai()).isFalse();
	}

	@Test
	void writesAPlainMessageWithoutTheModel() {
		assertThat(write(BAG, Occasion.PONGAL, "1400", true).text()).isEqualTo("இனிய பொங்கல் நல்வாழ்த்துகள்!\n"
				+ "குரோஷே பை: வழக்கமான விலை ₹1,450, இப்போது ₹1,400.\nவேண்டுமென்றால் எனக்கு மெசேஜ் அனுப்புங்கள்.\nKavya Crochet");
		assertThat(write(null, Occasion.NEW_YEAR, null, false).text())
			.isEqualTo("Happy New Year!\nWarm wishes to you and your family.\nKavya Crochet");
	}

}
