package com.duolaunch.voice;

import com.duolaunch.voice.SpeechException.Reason;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Sarvam's speech-to-text, Saaras v4. "codemix" mode keeps Tamil in Tamil script, English words in English and
 * numbers as digits. See https://docs.sarvam.ai/api/api-guides-tutorials/speech-to-text/rest-api.md
 * <p>
 * It sends no keyterms: in tests with ten voice notes, her product names as keyterms changed nothing in eight,
 * added a product she never said to one, wrote numbers as words in another, and made silence come back as a
 * product name.
 */
@Component
class SarvamSpeechToText implements SpeechToText {

	private static final Logger log = LoggerFactory.getLogger(SarvamSpeechToText.class);

	private final RestClient sarvam;

	private final SarvamKey key;

	@Autowired
	SarvamSpeechToText(@Value("${duo.sarvam.url:https://api.sarvam.ai}") String url,
			@Value("${SARVAM_API_KEY:}") String environmentKey,
			@Value("${duo.sarvam.key-file:${user.home}/.config/duo-launch/sarvam-key}") Path keyFile) {
		this(RestClient.builder().requestFactory(SarvamKey.timeouts()), url, environmentKey, keyFile);
	}

	/** Tests pass a builder that answers for Sarvam. */
	SarvamSpeechToText(RestClient.Builder builder, String url, String environmentKey, Path keyFile) {
		this.sarvam = builder.baseUrl(url).build();
		this.key = new SarvamKey(environmentKey, keyFile);
	}

	@Override
	public boolean ready() {
		return !key.value().isEmpty();
	}

	@Override
	public String transcribe(byte[] audio, String contentType) {
		String apiKey = key.required();
		var body = new LinkedMultiValueMap<String, Object>();
		body.add("model", "saaras:v4");
		body.add("mode", "codemix");
		body.add("language_code", "ta-IN");
		var fileHeaders = new HttpHeaders();
		fileHeaders.setContentType(MediaType.parseMediaType(contentType));
		body.add("file", new HttpEntity<>(new ByteArrayResource(audio) {
			@Override
			public String getFilename() {
				return "voice";
			}
		}, fileHeaders));
		try {
			Reply reply = sarvam.post()
				.uri("/speech-to-text")
				.header("api-subscription-key", apiKey)
				.contentType(MediaType.MULTIPART_FORM_DATA)
				.body(body)
				.retrieve()
				.body(Reply.class);
			String text = reply == null || reply.transcript() == null ? "" : reply.transcript().strip();
			if (text.isEmpty()) {
				throw new SpeechException(Reason.UNCLEAR, "Sarvam heard no words");
			}
			return text;
		}
		catch (RestClientResponseException error) {
			throw failure(error.getStatusCode());
		}
		catch (ResourceAccessException error) {
			throw new SpeechException(Reason.FAILED, "Could not reach Sarvam: " + error.getMessage());
		}
	}

	/** Only the status is logged: Sarvam's error text can repeat what she said. */
	private static SpeechException failure(HttpStatusCode status) {
		Reason reason = switch (status.value()) {
			case 401, 402, 403 -> Reason.UNAVAILABLE;
			case 400, 413, 415, 422 -> Reason.UNCLEAR;
			default -> Reason.FAILED;
		};
		log.warn("Sarvam answered {}{}", status.value(), status.value() == 402 ? ": no credit left" : "");
		return new SpeechException(reason, "Sarvam answered " + status.value());
	}

	record Reply(String transcript) {
	}

}
