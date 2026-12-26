package com.duolaunch.voice;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;

/** What all of Sarvam's services share: the key, read from the environment or else from a file outside Git. */
public record SarvamKey(String environmentKey, Path file) {

	private static final Logger log = LoggerFactory.getLogger(SarvamKey.class);

	/** Read each time, so a key saved while the app runs works straight away. Empty when there is none. */
	public String value() {
		if (!environmentKey.isBlank()) {
			return environmentKey.strip();
		}
		try {
			return Files.isReadable(file) ? Files.readString(file).strip() : "";
		}
		catch (IOException error) {
			log.warn("Could not read {}", file);
			return "";
		}
	}

	/** The key, or an exception saying where to put one. */
	String required() {
		String key = value();
		if (key.isEmpty()) {
			throw new SpeechException(SpeechException.Reason.UNAVAILABLE,
					"No Sarvam key: set SARVAM_API_KEY or create " + file);
		}
		return key;
	}

	static JdkClientHttpRequestFactory timeouts() {
		return timeouts(Duration.ofSeconds(30));
	}

	public static JdkClientHttpRequestFactory timeouts(Duration forReply) {
		var factory = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
		factory.setReadTimeout(forReply);
		return factory;
	}

}
