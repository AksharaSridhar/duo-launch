package com.duolaunch.voice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.duolaunch.voice.SpeechException.Reason;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SarvamTextToSpeechTests {

	private static final String URL = "https://sarvam.test/text-to-speech";

	private final RestClient.Builder builder = RestClient.builder();

	private final MockRestServiceServer sarvam = MockRestServiceServer.bindTo(builder).build();

	private final TextToSpeech reader = withKey("test-key");

	private TextToSpeech withKey(String key) {
		return new SarvamTextToSpeech(builder, "https://sarvam.test", new SarvamKey(key, Path.of("no-such-file")));
	}

	@Test
	void turnsWordsIntoAudio() {
		sarvam.expect(requestTo(URL))
			.andExpect(header("api-subscription-key", "test-key"))
			.andExpect(jsonPath("$.text").value("வணக்கம்"))
			.andExpect(jsonPath("$.language_code").value("ta-IN"))
			.andExpect(jsonPath("$.output_audio_codec").value("mp3"))
			.andRespond(withSuccess("{\"audios\":[\"AQID\"]}", MediaType.APPLICATION_JSON));
		assertThat(reader.speak("வணக்கம்", "ta")).containsExactly(1, 2, 3);
		sarvam.verify();
	}

	@Test
	void saysWhyItCannot() {
		assertThat(reasonFor(HttpStatus.PAYMENT_REQUIRED)).isEqualTo(Reason.UNAVAILABLE);
		assertThat(reasonFor(HttpStatus.FORBIDDEN)).isEqualTo(Reason.UNAVAILABLE);
		assertThat(reasonFor(HttpStatus.BAD_REQUEST)).isEqualTo(Reason.FAILED);
		assertThat(reasonFor(HttpStatus.TOO_MANY_REQUESTS)).isEqualTo(Reason.FAILED);
		sarvam.reset();
		sarvam.expect(requestTo(URL)).andRespond(withSuccess("{\"audios\":[]}", MediaType.APPLICATION_JSON));
		assertThat(reason(reader)).isEqualTo(Reason.FAILED);
		assertThat(reason(withKey(""))).isEqualTo(Reason.UNAVAILABLE);
	}

	private Reason reasonFor(HttpStatus status) {
		sarvam.reset();
		sarvam.expect(requestTo(URL)).andRespond(withStatus(status));
		return reason(reader);
	}

	private static Reason reason(TextToSpeech reader) {
		var thrown = new SpeechException[1];
		assertThatThrownBy(() -> reader.speak("hello", "en"))
			.isInstanceOfSatisfying(SpeechException.class, error -> thrown[0] = error);
		return thrown[0].reason();
	}

}
