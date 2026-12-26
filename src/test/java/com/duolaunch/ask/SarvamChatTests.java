package com.duolaunch.ask;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.duolaunch.product.Product;
import com.duolaunch.voice.SarvamKey;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SarvamChatTests {

	private static final String URL = "https://sarvam.test/v2/chat/completions";

	private static final List<Product> PRODUCTS = List
		.of(new Product(null, "Crochet bag", "குரோஷே பை", BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ONE));

	private final RestClient.Builder builder = RestClient.builder();

	private final MockRestServiceServer sarvam = MockRestServiceServer.bindTo(builder).build();

	private final LanguageModel chat = withKey("test-key");

	private LanguageModel withKey(String key) {
		return new SarvamChat(builder, "https://sarvam.test", new SarvamKey(key, Path.of("no-such-file")));
	}

	private void answers(String content) {
		sarvam.reset();
		sarvam.expect(requestTo(URL))
			.andExpect(header("api-subscription-key", "test-key"))
			.andRespond(withSuccess("{\"choices\":[{\"message\":{\"content\":%s}}]}".formatted(content),
					MediaType.APPLICATION_JSON));
	}

	@Test
	void readsAQuestion() {
		sarvam.expect(requestTo(URL))
			.andExpect(jsonPath("$.messages[1].content").value("pai evlo irukku, Devi"))
			.andExpect(jsonPath("$.response_format.json_schema.strict").value(true))
			.andExpect(jsonPath("$.response_format.json_schema.schema.properties.product.enum[1]").value("Crochet bag"))
			.andExpect(jsonPath("$.response_format.json_schema.schema.properties.topic.enum[0]").value("PROFIT"))
			.andRespond(withSuccess("""
					{"choices":[{"message":{"content":"{\\"topic\\":\\"STOCK\\",\\"period\\":\\"NONE\\",\\"product\\":\\"Crochet bag\\",\\"customer\\":\\"Devi\\"}"}}]}""",
					MediaType.APPLICATION_JSON));
		Question question = new ModelQuestions(chat).read("pai evlo irukku, Devi", PRODUCTS).orElseThrow();
		assertThat(question).isEqualTo(new Question(Topic.STOCK, Period.NONE, PRODUCTS.getFirst(), "Devi"));
	}

	@Test
	void ignoresNamesSheDidNotSay() {
		answers("""
				"{\\"topic\\":\\"OWED\\",\\"period\\":\\"NONE\\",\\"product\\":\\"Towel\\",\\"customer\\":\\"Devi\\"}\"""");
		assertThat(new ModelQuestions(chat).read("who has to pay", PRODUCTS))
			.contains(new Question(Topic.OWED, Period.NONE, null, null));
	}

	@Test
	void givesNoReplyWhenItCannot() {
		answers("\"not json\"");
		assertThat(new ModelQuestions(chat).read("hello", PRODUCTS)).isEmpty();
		answers("null");
		assertThat(chat.reply("", "hello", null)).isEmpty();
		sarvam.reset();
		sarvam.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.PAYMENT_REQUIRED));
		assertThat(chat.reply("", "hello", null)).isEmpty();
		sarvam.reset();
		assertThat(withKey("").reply("", "hello", null)).isEmpty();
	}

}
