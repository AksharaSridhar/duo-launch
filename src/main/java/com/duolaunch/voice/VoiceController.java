package com.duolaunch.voice;

import java.io.IOException;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Voice in: the page records her, this sends the audio on and returns the words for her to check. */
@RestController
@RequestMapping("/api/voice")
class VoiceController {

	/** What phone browsers record: Chrome and Android give WebM or Ogg, Safari and iPhones give MP4. */
	private static final Set<String> AUDIO = Set.of("audio/webm", "audio/ogg", "audio/mp4", "audio/mpeg", "audio/aac",
			"audio/wav", "audio/x-wav", "audio/x-m4a", "audio/m4a");

	/** Also set in application.properties, which stops bigger uploads before they reach here. */
	private static final long MAX_BYTES = 2 * 1024 * 1024;

	private final SpeechToText speech;

	VoiceController(SpeechToText speech) {
		this.speech = speech;
	}

	record Status(boolean ready) {
	}

	record Words(String text) {
	}

	@GetMapping
	Status status() {
		return new Status(speech.ready());
	}

	@PostMapping
	Words transcribe(@RequestParam MultipartFile audio)
			throws IOException {
		String type = audio.getContentType() == null ? "" : audio.getContentType().split(";")[0].strip().toLowerCase();
		if (!AUDIO.contains(type)) {
			throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
		}
		if (audio.getSize() > MAX_BYTES) {
			throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE);
		}
		if (audio.isEmpty()) {
			throw new SpeechException(SpeechException.Reason.UNCLEAR, "Empty recording");
		}
		return new Words(speech.transcribe(audio.getBytes(), type));
	}

	@ExceptionHandler
	ProblemDetail cannotTranscribe(SpeechException error) {
		HttpStatus status = switch (error.reason()) {
			case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
			case UNCLEAR -> HttpStatus.UNPROCESSABLE_CONTENT;
			case FAILED -> HttpStatus.BAD_GATEWAY;
		};
		return ProblemDetail.forStatus(status);
	}

}
