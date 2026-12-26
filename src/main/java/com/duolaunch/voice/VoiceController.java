package com.duolaunch.voice;

import com.duolaunch.account.SignedInOwner;
import com.duolaunch.entry.EntryService;
import com.duolaunch.entry.WeekInWords;
import jakarta.validation.constraints.Pattern;
import java.io.IOException;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/**
 * Voice in: the page records her, this sends the audio on and returns the words for her to check. Voice out: her
 * week, read aloud.
 */
@RestController
@RequestMapping("/api/voice")
class VoiceController {

	/** What phone browsers record: Chrome and Android give WebM or Ogg, Safari and iPhones give MP4. */
	private static final Set<String> AUDIO = Set.of("audio/webm", "audio/ogg", "audio/mp4", "audio/mpeg", "audio/aac",
			"audio/wav", "audio/x-wav", "audio/x-m4a", "audio/m4a");

	/** Also set in application.properties, which stops bigger uploads before they reach here. */
	private static final long MAX_BYTES = 2 * 1024 * 1024;

	private final SpeechToText speech;

	private final TextToSpeech reader;

	private final EntryService entries;

	VoiceController(SpeechToText speech, TextToSpeech reader, EntryService entries) {
		this.speech = speech;
		this.reader = reader;
		this.entries = entries;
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

	/**
	 * Her week read aloud, as MP3. The words come from her records and never from the page, so nobody can spend
	 * speech credits on other text.
	 */
	@PostMapping("/week")
	ResponseEntity<byte[]> week(@AuthenticationPrincipal SignedInOwner owner,
			@RequestParam @Pattern(regexp = "ta|en") String language) {
		WeekInWords words = entries.week(owner.id()).words();
		return ResponseEntity.ok()
			.contentType(MediaType.valueOf("audio/mpeg"))
			.body(reader.speak(language.equals("ta") ? words.taAloud() : words.en(), language));
	}

	@ExceptionHandler
	ProblemDetail voiceFailed(SpeechException error) {
		HttpStatus status = switch (error.reason()) {
			case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
			case UNCLEAR -> HttpStatus.UNPROCESSABLE_CONTENT;
			case FAILED -> HttpStatus.BAD_GATEWAY;
		};
		return ProblemDetail.forStatus(status);
	}

}
