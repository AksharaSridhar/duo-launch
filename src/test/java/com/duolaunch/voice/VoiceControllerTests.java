package com.duolaunch.voice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.entry.LedgerEntryRepository;
import com.duolaunch.product.ProductRepository;
import com.duolaunch.voice.SpeechException.Reason;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class VoiceControllerTests {

	private static final MockMultipartFile RECORDING = new MockMultipartFile("audio", "voice",
			"audio/webm;codecs=opus", new byte[] { 1, 2, 3 });

	@Autowired
	private MockMvc mvc;

	@Autowired
	private AccountRepository accounts;

	@Autowired
	private ProductRepository products;

	@Autowired
	private LedgerEntryRepository entries;

	@MockitoBean
	private SpeechToText speech;

	private MockHttpSession owner;

	@BeforeEach
	void signUp() throws Exception {
		entries.deleteAll();
		products.deleteAll();
		accounts.deleteAll();
		owner = (MockHttpSession) mvc
			.perform(post("/api/account/signup").with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"mobile":"9876543210","pin":"482915","name":"Meena","businessName":"Meena Crochet"}"""))
			.andExpect(status().isCreated())
			.andReturn()
			.getRequest()
			.getSession(false);
	}

	@Test
	void writesDownWhatSheSaid() throws Exception {
		given(speech.transcribe(any(), eq("audio/webm")))
			.willReturn("2 குரோஷே பை ₹900-க்கு வித்தேன்");
		send(RECORDING).andExpect(status().isOk()).andExpect(jsonPath("$.text").value("2 குரோஷே பை ₹900-க்கு வித்தேன்"));
	}

	@Test
	void saysWhetherVoiceIsOn() throws Exception {
		given(speech.ready()).willReturn(true);
		mvc.perform(get("/api/voice").session(owner)).andExpect(jsonPath("$.ready").value(true));
	}

	@Test
	void onlyForOwnersFromThisSite() throws Exception {
		mvc.perform(multipart("/api/voice").file(RECORDING).with(csrf())).andExpect(status().isUnauthorized());
		mvc.perform(multipart("/api/voice").file(RECORDING).session(owner)).andExpect(status().isForbidden());
		mvc.perform(get("/api/voice")).andExpect(status().isUnauthorized());
		verify(speech, never()).transcribe(any(), any());
	}

	@Test
	void acceptsOnlyRecordings() throws Exception {
		send(new MockMultipartFile("audio", "notes.txt", "text/plain", new byte[] { 1 }))
			.andExpect(status().isUnsupportedMediaType());
		send(new MockMultipartFile("audio", "voice", "audio/mp4", new byte[0])).andExpect(status().is(422));
		send(new MockMultipartFile("audio", "voice", "audio/mp4", new byte[3 * 1024 * 1024]))
			.andExpect(status().is(413));
		verify(speech, never()).transcribe(any(), any());
	}

	@Test
	void tellsThePageWhatWentWrong() throws Exception {
		willThrow(new SpeechException(Reason.UNAVAILABLE, "no key")).given(speech).transcribe(any(), any());
		send(RECORDING).andExpect(status().isServiceUnavailable());
		willThrow(new SpeechException(Reason.UNCLEAR, "silence")).given(speech).transcribe(any(), any());
		send(RECORDING).andExpect(status().is(422));
		willThrow(new SpeechException(Reason.FAILED, "timeout")).given(speech).transcribe(any(), any());
		send(RECORDING).andExpect(status().isBadGateway());
	}

	private ResultActions send(MockMultipartFile file) throws Exception {
		return mvc.perform(multipart("/api/voice").file(file).session(owner).with(csrf()));
	}

}
