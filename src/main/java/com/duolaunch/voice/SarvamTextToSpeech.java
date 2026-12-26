package com.duolaunch.voice;

import com.duolaunch.voice.SpeechException.Reason;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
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
 * Sarvam's text-to-speech, Bulbul v3, in a voice Sarvam recommends for both Tamil and Indian English. See
 * https://docs.sarvam.ai/api/api-guides-tutorials/text-to-speech/rest-api.md
 */
@Component
class SarvamTextToSpeech implements TextToSpeech {

	private static final Logger log = LoggerFactory.getLogger(SarvamTextToSpeech.class);

	private final RestClient sarvam;

	private final SarvamKey key;

	@Autowired
	SarvamTextToSpeech(@Value("${duo.sarvam.url:https://api.sarvam.ai}") String url,
			@Value("${SARVAM_API_KEY:}") String environmentKey,
			@Value("${duo.sarvam.key-file:${user.home}/.config/duo-launch/sarvam-key}") Path keyFile) {
		this(RestClient.builder().requestFactory(SarvamKey.timeouts()), url, new SarvamKey(environmentKey, keyFile));
	}

	/** Tests pass a builder that answers for Sarvam. */
	SarvamTextToSpeech(RestClient.Builder builder, String url, SarvamKey key) {
		this.sarvam = builder.baseUrl(url).build();
		this.key = key;
	}

	@Override
	public byte[] speak(String text, String language) {
		String apiKey = key.required();
		try {
			Reply reply = sarvam.post()
				.uri("/text-to-speech")
				.header("api-subscription-key", apiKey)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("text", text, "language_code", language + "-IN", "model", "bulbul:v3", "speaker", "ishita",
						"output_audio_codec", "mp3"))
				.retrieve()
				.body(Reply.class);
			if (reply == null || reply.audios() == null || reply.audios().isEmpty()) {
				throw new SpeechException(Reason.FAILED, "Sarvam sent no audio");
			}
			return Base64.getDecoder().decode(reply.audios().getFirst());
		}
		catch (RestClientResponseException error) {
			int status = error.getStatusCode().value();
			// Only the status is logged: Sarvam's error text can repeat her figures.
			log.warn("Sarvam answered {}{}", status, status == 402 ? ": no credit left" : "");
			throw new SpeechException(status >= 401 && status <= 403 ? Reason.UNAVAILABLE : Reason.FAILED,
					"Sarvam answered " + status);
		}
		catch (RestClientException | IllegalArgumentException error) {
			throw new SpeechException(Reason.FAILED, "No speech from Sarvam: " + error.getClass().getSimpleName());
		}
	}

	record Reply(List<String> audios) {
	}

}
