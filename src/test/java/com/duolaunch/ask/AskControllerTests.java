package com.duolaunch.ask;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.entry.LedgerEntryRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import com.duolaunch.voice.TextToSpeech;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class AskControllerTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private AccountRepository accounts;

	@Autowired
	private ProductRepository products;

	@Autowired
	private LedgerEntryRepository entries;

	@MockitoBean
	private LanguageModel model;

	@MockitoBean
	private TextToSpeech reader;

	private MockHttpSession kavya;

	private Long bag;

	@BeforeEach
	void startWithSomeRecords() throws Exception {
		entries.deleteAll();
		products.deleteAll();
		accounts.deleteAll();
		when(model.reply(anyString(), anyString(), any())).thenReturn(Optional.empty());
		kavya = signUp("9876543210");
		var owner = accounts.findByMobile("9876543210").orElseThrow();
		bag = products.save(new Product(owner, "Bag", "பை", new BigDecimal("450"), new BigDecimal("150"),
				new BigDecimal("10"))).getId();
		products.save(new Product(owner, "Key chain", "கீ செயின்", new BigDecimal("80"), new BigDecimal("70"),
				new BigDecimal("20")));
		send("/api/entries", """
				{"lines":[{"type":"SALE","productId":%d,"quantity":8,"amount":3600,"customer":"தேவி","owed":400},
				{"type":"SALE","productId":%d,"quantity":1,"amount":450,"customer":"Latha","owed":50},
				{"type":"PURCHASE","itemName":"yarn","amount":700},
				{"type":"PURCHASE","itemName":"bus","amount":100}]}""".formatted(bag, bag)).andExpect(status().isCreated());
	}

	private MockHttpSession signUp(String mobile) throws Exception {
		return (MockHttpSession) mvc.perform(post("/api/account/signup").with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"mobile\":\"%s\",\"name\":\"Kavya\",\"businessName\":\"Kavya Crochet\",\"pin\":\"482915\"}".formatted(mobile)))
			.andExpect(status().isCreated())
			.andReturn()
			.getRequest()
			.getSession();
	}

	private ResultActions send(String path, String body) throws Exception {
		return mvc.perform(post(path).session(kavya).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private ResultActions ask(String text) throws Exception {
		return send("/api/ask", "{\"text\":\"%s\"}".formatted(text)).andExpect(status().isOk());
	}

	@Test
	void answersFromHerRecordsWithoutAi() throws Exception {
		ask("How much profit this week?").andExpect(jsonPath("$.en").value(
				"In the last 7 days, you sold things worth ₹4,050. Your profit on that is ₹2,700, after what it cost to make."))
			.andExpect(jsonPath("$.taAloud").value(containsString("4,050 ரூபாய்க்கு")))
			.andExpect(jsonPath("$.go").value("week"))
			.andExpect(jsonPath("$.ai").value(false));
		ask("இன்னைக்கு எவ்வளவு செலவு?").andExpect(jsonPath("$.ta")
			.value("இன்று மொத்தம் ₹800 செலவு செய்திருக்கிறீர்கள். அதிகம் செலவானது yarn: ₹700."));
		ask("How much money is left?").andExpect(jsonPath("$.en").value(containsString("That leaves ₹3,250.")));
		ask("What sells the most?").andExpect(jsonPath("$.en")
			.value("In the last 7 days, your best seller was Bag: 9 sold, for ₹4,050. Not sold in that time: Key chain."));
		ask("How many bags are left?").andExpect(jsonPath("$.en").value("Bag: 1 left. It is running low."));
		ask("What should I make next?").andExpect(jsonPath("$.en")
			.value("Make more of what sells and will run out soon. Bag: 9 sold in the last 30 days, 1 left."));
		ask("Are my prices okay?").andExpect(jsonPath("$.en").value(
				"Key chain: You keep only ₹12 of every ₹100. A price of ₹100 would earn you ₹30 on each."));
		ask("sales last year").andExpect(jsonPath("$.en").value(containsString("Please ask about one of those")));
		verify(model, never()).reply(anyString(), anyString(), any());
		assertThat(entries.count()).isEqualTo(4);
	}

	@Test
	void saysWhoOwesButNamesNobodyAloud() throws Exception {
		ask("Who owes me money?")
			.andExpect(jsonPath("$.en").value("2 customers still have to pay you ₹450 in all: தேவி ₹400, Latha ₹50."))
			.andExpect(jsonPath("$.enAloud").value("2 customers still have to pay you ₹450 in all."));
		// Her name is found however it is written, without the model.
		ask("How much does Devi owe?").andExpect(jsonPath("$.en").value("தேவி still has to pay you ₹400."))
			.andExpect(jsonPath("$.taAloud").value(not(containsString("தேவி"))));
		verify(model, never()).reply(anyString(), anyString(), any());
	}

	@Test
	void asksTheModelWhenTheRulesCannotTell() throws Exception {
		when(model.reply(anyString(), eq("கையில எவ்வளவு காசு நிக்குது"), any())).thenReturn(Optional
			.of("{\"topic\":\"LEFT_OVER\",\"period\":\"TODAY\",\"product\":\"\",\"customer\":\"\"}"));
		ask("கையில எவ்வளவு காசு நிக்குது").andExpect(jsonPath("$.ai").value(true))
			.andExpect(jsonPath("$.en").value(containsString("In the last 7 days")))
			.andExpect(jsonPath("$.en").value(containsString("That leaves ₹3,250.")));
		// The model gets her question and product names, and none of her figures or customers.
		ArgumentCaptor<String> instructions = ArgumentCaptor.forClass(String.class);
		verify(model).reply(instructions.capture(), anyString(), any());
		assertThat(instructions.getValue()).contains("Bag = பை").doesNotContain("450", "4,050", "தேவி", "Kavya");
		// Without the model it says so, and doesn't guess.
		ask("Who is the prime minister?").andExpect(jsonPath("$.topic").value("OTHER"))
			.andExpect(jsonPath("$.en").value(containsString("I can't answer that")));
		when(model.reply(anyString(), eq("How much does Revathi owe?"), any())).thenReturn(Optional
			.of("{\"topic\":\"OWED\",\"period\":\"NONE\",\"product\":\"\",\"customer\":\"Revathi\"}"));
		ask("How much does Revathi owe?")
			.andExpect(jsonPath("$.en").value("I found no customer called Revathi in your records."))
			.andExpect(jsonPath("$.enAloud").value(not(containsString("Revathi"))));
	}

	@Test
	void readsAnAnswerAloudFromItsOwnWords() throws Exception {
		when(reader.speak("2 வாடிக்கையாளர்கள் மொத்தம் 450 ரூபாய் தர வேண்டும்.", "ta")).thenReturn(new byte[] { 1 });
		send("/api/ask/aloud", "{\"topic\":\"OWED\",\"period\":\"NONE\",\"language\":\"ta\"}").andExpect(status().isOk())
			.andExpect(content().contentType("audio/mpeg"));
		send("/api/ask/aloud", "{\"topic\":\"OWED\",\"period\":\"NONE\",\"language\":\"fr\"}")
			.andExpect(status().isBadRequest());
	}

	@Test
	void draftsAMessageAndChecksThePrice() throws Exception {
		when(model.reply(anyString(), anyString(), eq(null)))
			.thenReturn(Optional.of("Happy Pongal! 🌾\nBags are usually ₹450, now ₹180."));
		offer("\"productId\":%d,\"occasion\":\"PONGAL\",\"offerPrice\":180".formatted(bag)).andExpect(status().isOk())
			.andExpect(jsonPath("$.text").value("Happy Pongal! 🌾\nBags are usually ₹450, now ₹180.\nKavya Crochet"))
			.andExpect(jsonPath("$.ai").value(true))
			.andExpect(jsonPath("$.price.level").value("THIN"));
		offer("\"productId\":%d,\"offerPrice\":450".formatted(bag)).andExpect(status().isUnprocessableContent());
		offer("\"offerPrice\":100").andExpect(status().isBadRequest());
		offer("\"occasion\":\"PONGAL\"").andExpect(status().isOk()).andExpect(jsonPath("$.price").isEmpty());
	}

	private ResultActions offer(String fields) throws Exception {
		return send("/api/ask/message", "{%s,\"language\":\"en\"}".formatted(fields));
	}

	@Test
	void keepsOwnersApart() throws Exception {
		kavya = signUp("9876543211");
		ask("Who owes me money?").andExpect(jsonPath("$.en").value("No customer owes you anything."));
		offer("\"productId\":" + bag).andExpect(status().isNotFound());
		send("/api/ask/aloud",
				"{\"topic\":\"STOCK\",\"period\":\"NONE\",\"productId\":%d,\"language\":\"en\"}".formatted(bag))
			.andExpect(status().isNotFound());
		mvc.perform(post("/api/ask").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"hi\"}"))
			.andExpect(status().isUnauthorized());
	}

}
