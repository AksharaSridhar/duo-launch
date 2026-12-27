package com.duolaunch.ask;

import com.duolaunch.voice.SarvamKey;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Sarvam's chat model for conversations, which answers in under a second. In tests its bigger sibling took five
 * seconds and wrote no better Tamil. See https://docs.sarvam.ai/api/token-factory/chat-completions.md
 */
@Component
class SarvamChat implements LanguageModel {

	private static final Logger log = LoggerFactory.getLogger(SarvamChat.class);

	private final RestClient sarvam;

	private final SarvamKey key;

	@Autowired
	SarvamChat(@Value("${duo.sarvam.url:https://api.sarvam.ai}") String url,
			@Value("${SARVAM_API_KEY:}") String environmentKey,
			@Value("${duo.sarvam.key-file:${user.home}/.config/duo-launch/sarvam-key}") Path keyFile) {
		// She is waiting for an answer, so give up sooner than for a voice note.
		this(RestClient.builder().requestFactory(SarvamKey.timeouts(Duration.ofSeconds(10))), url,
				new SarvamKey(environmentKey, keyFile));
	}

	/** Tests pass a builder that answers for Sarvam. */
	SarvamChat(RestClient.Builder builder, String url, SarvamKey key) {
		this.sarvam = builder.baseUrl(url).build();
		this.key = key;
	}

	@Override
	public Optional<String> reply(String instructions, String message, Map<String, Object> shape) {
		String apiKey = key.value();
		if (apiKey.isEmpty()) {
			return Optional.empty();
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("model", "sarvam-105b-conversations");
		body.put("messages", List.of(Map.of("role", "system", "content", instructions),
				Map.of("role", "user", "content", message)));
		// Room for a sentence with several sales in it.
		body.put("max_tokens", 900);
		// The same question should be understood the same way; messages may vary.
		body.put("temperature", shape == null ? 0.6 : 0);
		if (shape != null) {
			body.put("response_format", Map.of("type", "json_schema", "json_schema",
					Map.of("name", "reply", "strict", true, "schema", shape)));
		}
		try {
			Reply reply = sarvam.post()
				.uri("/v2/chat/completions")
				.header("api-subscription-key", apiKey)
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.retrieve()
				.body(Reply.class);
			if (reply == null || reply.choices() == null || reply.choices().isEmpty()
					|| reply.choices().getFirst().message() == null) {
				return Optional.empty();
			}
			return Optional.ofNullable(reply.choices().getFirst().message().content())
				.map(String::strip)
				.filter(text -> !text.isEmpty());
		}
		catch (RestClientResponseException error) {
			// Only the status is logged: Sarvam's error text can repeat what she asked.
			int status = error.getStatusCode().value();
			log.warn("Sarvam's chat model answered {}{}", status, status == 402 ? ": no credit left" : "");
		}
		catch (RestClientException error) {
			log.warn("No reply from Sarvam's chat model: {}", error.getClass().getSimpleName());
		}
		return Optional.empty();
	}

	record Reply(List<Choice> choices) {
	}

	record Choice(Message message) {
	}

	record Message(String content) {
	}

}
