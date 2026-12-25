package com.duolaunch.voice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.duolaunch.voice.SpeechException.Reason;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SarvamSpeechToTextTests {

	private static final byte[] AUDIO = "not really audio".getBytes(StandardCharsets.UTF_8);

	@TempDir
	Path folder;

	private final RestClient.Builder builder = RestClient.builder();

	private final MockRestServiceServer sarvam = MockRestServiceServer.bindTo(builder).build();

	private SarvamSpeechToText withKeyFile(String contents) throws Exception {
		Path file = folder.resolve("sarvam-key");
		if (contents != null) {
			Files.writeString(file, contents);
		}
		return new SarvamSpeechToText(builder, "https://sarvam.test", "", file);
	}

	@Test
	void sendsTheRecording() throws Exception {
		sarvam.expect(requestTo("https://sarvam.test/speech-to-text"))
			.andExpect(method(HttpMethod.POST))
			.andExpect(header("api-subscription-key", "test-key"))
			.andExpect(content().string(allOf(containsString("saaras:v4"), containsString("codemix"),
					containsString("ta-IN"), not(containsString("keyterms")),
					containsString("Content-Type: audio/webm"), containsString("not really audio"))))
			.andRespond(withSuccess("{\"transcript\":\" 10 முறுக்கு packet வித்தேன் \"}", MediaType.APPLICATION_JSON));

		String text = withKeyFile("test-key\n").transcribe(AUDIO, "audio/webm");

		assertThat(text).isEqualTo("10 முறுக்கு packet வித்தேன்");
		sarvam.verify();
	}

	@Test
	void isOffWithoutAKey() throws Exception {
		SarvamSpeechToText speech = withKeyFile(null);
		assertThat(speech.ready()).isFalse();
		assertThatThrownBy(() -> speech.transcribe(AUDIO, "audio/webm"))
			.extracting(error -> ((SpeechException) error).reason())
			.isEqualTo(Reason.UNAVAILABLE);
		assertThat(withKeyFile("  \n").ready()).isFalse();
	}

	@Test
	void prefersTheEnvironmentKey() throws Exception {
		assertThat(new SarvamSpeechToText(builder, "https://sarvam.test", "from-env", folder.resolve("none")).ready())
			.isTrue();
	}

	@Test
	void sortsOutSarvamsAnswers() throws Exception {
		check(HttpStatus.FORBIDDEN, Reason.UNAVAILABLE);
		check(HttpStatus.PAYMENT_REQUIRED, Reason.UNAVAILABLE);
		check(HttpStatus.BAD_REQUEST, Reason.UNCLEAR);
		check(HttpStatus.INTERNAL_SERVER_ERROR, Reason.FAILED);
	}

	@Test
	void treatsSilenceAsUnclear() throws Exception {
		sarvam.expect(requestTo("https://sarvam.test/speech-to-text"))
			.andRespond(withSuccess("{\"transcript\":\"\"}", MediaType.APPLICATION_JSON));
		assertThatThrownBy(() -> withKeyFile("test-key").transcribe(AUDIO, "audio/mp4"))
			.extracting(error -> ((SpeechException) error).reason())
			.isEqualTo(Reason.UNCLEAR);
	}

	private void check(HttpStatus status, Reason expected) throws Exception {
		sarvam.reset();
		sarvam.expect(requestTo("https://sarvam.test/speech-to-text")).andRespond(withStatus(status));
		assertThatThrownBy(() -> withKeyFile("test-key").transcribe(AUDIO, "audio/webm"))
			.extracting(error -> ((SpeechException) error).reason())
			.isEqualTo(expected);
	}

}
