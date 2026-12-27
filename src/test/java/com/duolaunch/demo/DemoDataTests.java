package com.duolaunch.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.entry.LedgerEntryRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductPhoto;
import com.duolaunch.product.ProductPhotoRepository;
import com.duolaunch.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = { "duo.demo.enabled=true", "duo.demo.mobile=9000012345", "duo.demo.pin=246810",
		"spring.datasource.url=jdbc:h2:mem:demo" })
@AutoConfigureMockMvc
class DemoDataTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	DemoData demo;

	@Autowired
	AccountRepository accounts;

	@Autowired
	LedgerEntryRepository entries;

	@Autowired
	ProductRepository products;

	@Autowired
	ProductPhotoRepository photos;

	@Test
	void keepsAPictureSheChoseForADemoProduct() {
		byte[] chosen = { 1, 2, 3 };
		photos.save(new ProductPhoto(bag().getId(), chosen));
		demo.run(null);
		assertThat(photos.findById(bag().getId()).orElseThrow().getJpeg()).isEqualTo(chosen);
		assertThat(photos.count()).isEqualTo(4);
	}

	private Product bag() {
		return products.findAll().stream().filter(product -> product.getName().equals("Crochet bag")).findFirst().orElseThrow();
	}

	@Test
	void makesAWeekWithGainsLossesAndMoneyOwed() throws Exception {
		long count = entries.count();
		// Starting again replaces the demo account instead of adding a second copy.
		demo.run(null);
		assertThat(entries.count()).isEqualTo(count);
		assertThat(accounts.count()).isOne();

		MockHttpSession session = (MockHttpSession) mvc
			.perform(post("/api/account/login").session(new MockHttpSession())
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mobile\":\"9000012345\",\"pin\":\"246810\"}"))
			.andExpect(status().isOk())
			.andReturn()
			.getRequest()
			.getSession(false);
		mvc.perform(get("/api/entries/week").session(session))
			.andExpect(jsonPath("$.sales").value(4280))
			.andExpect(jsonPath("$.spending").value(2120))
			.andExpect(jsonPath("$.salesBefore").value(2890))
			.andExpect(jsonPath("$.collected").value(450))
			.andExpect(jsonPath("$.toCollect").value(800))
			.andExpect(jsonPath("$.returned").value(450))
			// The yarn order and the day of bills cost more than those days' sales.
			.andExpect(jsonPath("$.days[1].spending").value(1350))
			.andExpect(jsonPath("$.days[4].spending").value(650))
			.andExpect(jsonPath("$.best[0].name").value("Crochet bag"));
		mvc.perform(get("/api/products").session(session))
			.andExpect(jsonPath("$.length()").value(4))
			.andExpect(jsonPath("$[3].photo").isNumber());
		// Months of earlier records for the loan summary. They leave today's stock as the last three weeks made it.
		mvc.perform(get("/api/entries/summary?months=3").session(session))
			.andExpect(jsonPath("$.monthsAveraged").value(2))
			.andExpect(jsonPath("$.months[0].sales").value(org.hamcrest.Matchers.greaterThan(5000.0)))
			.andExpect(jsonPath("$.toCollect").value(800));
		mvc.perform(get("/api/products").session(session))
			.andExpect(jsonPath("$[?(@.name == 'Coaster set')].stock").value(org.hamcrest.Matchers.contains(2.0)))
			// Two things run low, so the reminder shows.
			.andExpect(jsonPath("$[?(@.low == true)].name")
				.value(org.hamcrest.Matchers.contains("Baby cap", "Coaster set")));
	}

}
