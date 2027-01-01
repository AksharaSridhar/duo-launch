package com.duolaunch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.entry.LedgerEntryRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class DuoLaunchApplicationTests {

	private static final String PIN = "482915";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private AccountRepository accounts;

	@Autowired
	private ProductRepository products;

	@Autowired
	private LedgerEntryRepository entries;

	private MockHttpSession lakshmi;

	private Long murukku;

	@BeforeEach
	void startWithOneOwnerAndProduct() throws Exception {
		entries.deleteAll();
		products.deleteAll();
		accounts.deleteAll();
		lakshmi = signUp("9876543210");
		murukku = products.save(new Product(accounts.findByMobile("9876543210").orElseThrow(), "Murukku", "முறுக்கு",
				new BigDecimal("30"), new BigDecimal("18"), new BigDecimal("25"))).getId();
	}

	@Test
	void understandingSavesNothing() throws Exception {
		send(lakshmi, post("/api/entries/understand"), "{\"text\":\"sold 10 murukku\"}").andExpect(status().isOk())
			.andExpect(jsonPath("$[0].productId").value(murukku))
			.andExpect(jsonPath("$[0].amount").value(300));
		assertThat(entries.count()).isZero();
		assertStock("25");
	}

	@Test
	void confirmingUpdatesStockAndTotals() throws Exception {
		send(lakshmi, post("/api/entries"), """
				{"originalText":"test","lines":[
				{"type":"SALE","productId":%d,"quantity":10,"amount":300},
				{"type":"MADE","productId":%d,"quantity":4},
				{"type":"PURCHASE","itemName":"flour","quantity":5,"unit":"kg","amount":120}]}""".formatted(murukku,
				murukku))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$[0].unitCost").value(18));
		assertStock("19");
		mvc.perform(get("/api/entries/today").session(lakshmi))
			.andExpect(jsonPath("$.sales").value(300))
			.andExpect(jsonPath("$.spending").value(120));
		mvc.perform(get("/api/entries").session(lakshmi)).andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0].productId").isEmpty())
			.andExpect(jsonPath("$[1].productId").value(murukku));
	}

	@Test
	void remindsWhenAProductRunsLow() throws Exception {
		saveMurukku("12", "10").andExpect(jsonPath("$.low").value(false));
		send(lakshmi, post("/api/entries"), sale(murukku)).andExpect(status().isCreated());
		mvc.perform(get("/api/products").session(lakshmi)).andExpect(jsonPath("$[0].low").value(false));
		send(lakshmi, post("/api/entries"), sale(murukku)).andExpect(status().isCreated());
		mvc.perform(get("/api/products").session(lakshmi))
			.andExpect(jsonPath("$[0].stock").value(10))
			.andExpect(jsonPath("$[0].low").value(true));
		saveMurukku("0", "null").andExpect(jsonPath("$.low").value(false));
		saveMurukku("0", "0").andExpect(jsonPath("$.low").value(true));
		saveMurukku("5", "-1").andExpect(status().isBadRequest());
	}

	private ResultActions saveMurukku(String stock, String lowAt) throws Exception {
		return send(lakshmi, put("/api/products/" + murukku),
				"{\"name\":\"Murukku\",\"price\":30,\"cost\":18,\"stock\":%s,\"lowAt\":%s}".formatted(stock, lowAt));
	}

	@Test
	void oneBadLineSavesNothing() throws Exception {
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%d,"quantity":10,"amount":300},
				{"type":"PURCHASE","itemName":"flour"}]}""".formatted(murukku))
			.andExpect(status().isBadRequest());
		assertThat(entries.count()).isZero();
		assertStock("25");
	}

	@Test
	void remembersWhatACustomerStillOwes() throws Exception {
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%d,"quantity":5,"amount":150,"customer":" Devi ","owed":100}]}"""
			.formatted(murukku))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$[0].customer").value("Devi"))
			.andExpect(jsonPath("$[0].owed").value(100));
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%d,"quantity":1,"amount":30,"owed":31}]}""".formatted(murukku))
			.andExpect(status().isBadRequest());
		assertThat(entries.count()).isOne();
	}

	@Test
	void paymentsLowerWhatACustomerOwes() throws Exception {
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%d,"quantity":5,"amount":150,"customer":"Devi","owed":100},
				{"type":"SALE","productId":%d,"quantity":2,"amount":60,"customer":"Priya","owed":60}]}"""
			.formatted(murukku, murukku))
			.andExpect(status().isCreated());
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$[0].customer").value("Devi"))
			.andExpect(jsonPath("$[0].amount").value(100))
			.andExpect(jsonPath("$[1].customer").value("Priya"));

		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"PAYMENT","customer":" devi ","amount":40}]}""")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$[0].customer").value("Devi"))
			.andExpect(jsonPath("$[0].amount").value(40));
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$[0].customer").value("Devi"))
			.andExpect(jsonPath("$[0].amount").value(60));
		mvc.perform(get("/api/entries/today").session(lakshmi)).andExpect(jsonPath("$.sales").value(210));

		// More than she owes, someone who owes nothing, or two payments that together are too much.
		for (String wrong : new String[] { "{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":61}",
				"{\"type\":\"PAYMENT\",\"customer\":\"Kavya\",\"amount\":10}",
				"{\"type\":\"PAYMENT\",\"customer\":\"Priya\",\"amount\":40},{\"type\":\"PAYMENT\",\"customer\":\"Priya\",\"amount\":40}" }) {
			send(lakshmi, post("/api/entries"), "{\"lines\":[" + wrong + "]}").andExpect(status().isBadRequest());
		}

		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"PAYMENT","customer":"Priya","amount":60}]}""").andExpect(status().isCreated());
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].customer").value("Devi"));
		MockHttpSession meena = signUp("9123456781");
		mvc.perform(get("/api/entries/owed").session(meena)).andExpect(jsonPath("$.length()").value(0));
		send(meena, post("/api/entries"), """
				{"lines":[{"type":"PAYMENT","customer":"Devi","amount":10}]}""").andExpect(status().isBadRequest());
	}

	@Test
	void listsTheSalesACustomerStillOwesFor() throws Exception {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%1$d,"quantity":2,"amount":60,"customer":"Devi","owed":60,"entryDate":"%2$s"},
				{"type":"SALE","productId":%1$d,"quantity":3,"amount":90,"customer":"Devi","owed":50}]}"""
			.formatted(murukku, today.minusDays(3)))
			.andExpect(status().isCreated());
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$[0].amount").value(110))
			.andExpect(jsonPath("$[0].sales.length()").value(2))
			.andExpect(jsonPath("$[0].sales[0].item").value("Murukku"))
			.andExpect(jsonPath("$[0].sales[0].date").value(today.minusDays(3).toString()))
			.andExpect(jsonPath("$[0].sales[0].owed").value(60));

		// A payment clears the oldest sale first, and part of the next.
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"PAYMENT","customer":"Devi","amount":80}]}""").andExpect(status().isCreated());
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$[0].amount").value(30))
			.andExpect(jsonPath("$[0].sales.length()").value(1))
			.andExpect(jsonPath("$[0].sales[0].date").value(today.toString()))
			.andExpect(jsonPath("$[0].sales[0].owed").value(30));
	}

	@Test
	void billsEverythingACustomerBoughtThatDay() throws Exception {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%1$d,"quantity":1,"amount":30,"customer":"Devi","owed":30,"entryDate":"%2$s"},
				{"type":"SALE","productId":%1$d,"quantity":3,"amount":90,"customer":"Devi","owed":50},
				{"type":"SALE","productId":%1$d,"quantity":2,"amount":60,"customer":"devi "},
				{"type":"SALE","productId":%1$d,"quantity":4,"amount":120,"customer":"Priya"},
				{"type":"SALE","productId":%1$d,"quantity":5,"amount":150},
				{"type":"PURCHASE","itemName":"Oil","amount":100}]}""".formatted(murukku, today.minusDays(3)))
			.andExpect(status().isCreated());
		var saved = entries.findAll().stream().sorted(java.util.Comparator.comparing(entry -> entry.getId())).toList();
		String devi = "/api/entries/" + saved.get(2).getId() + "/bill";
		mvc.perform(get(devi).session(lakshmi))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.number").value(saved.get(1).getId()))
			.andExpect(jsonPath("$.lines.length()").value(2))
			.andExpect(jsonPath("$.total").value(150))
			.andExpect(jsonPath("$.paid").value(100))
			.andExpect(jsonPath("$.due").value(50));

		// Her payment clears the older sale first; what is left of it comes off this bill.
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"PAYMENT","customer":"Devi","amount":50}]}""").andExpect(status().isCreated());
		mvc.perform(get(devi).session(lakshmi))
			.andExpect(jsonPath("$.paid").value(120))
			.andExpect(jsonPath("$.due").value(30));

		mvc.perform(get("/api/entries/" + saved.get(4).getId() + "/bill").session(lakshmi))
			.andExpect(jsonPath("$.lines.length()").value(1))
			.andExpect(jsonPath("$.total").value(150))
			.andExpect(jsonPath("$.due").value(0));
		mvc.perform(get("/api/entries/" + saved.get(5).getId() + "/bill").session(lakshmi))
			.andExpect(status().isNotFound());
		mvc.perform(get(devi).session(signUp("9123456780"))).andExpect(status().isNotFound());
	}

	@Test
	void moneyOwedNeedsAName() throws Exception {
		for (String customer : new String[] { "", ",\"customer\":\"  \"" }) {
			send(lakshmi, post("/api/entries"), """
					{"lines":[{"type":"SALE","productId":%d,"quantity":1,"amount":30,"owed":10%s}]}""".formatted(murukku, customer))
				.andExpect(status().isBadRequest());
		}
	}

	@Test
	void joinsWhatWasSoldBeforeAndAfterARename() throws Exception {
		send(lakshmi, post("/api/entries"), sale(murukku)).andExpect(status().isCreated());
		send(lakshmi, put("/api/products/" + murukku), product("Butter murukku", 30)).andExpect(status().isOk());
		send(lakshmi, post("/api/entries"), sale(murukku)).andExpect(status().isCreated());
		for (String page : new String[] { "week", "summary?months=3" }) {
			mvc.perform(get("/api/entries/" + page).session(lakshmi))
				.andExpect(jsonPath("$.best.length()").value(1))
				.andExpect(jsonPath("$.best[0].name").value("Butter murukku"));
		}
	}

	/** She sells 3 at ₹25 on credit and an older one at ₹30, then 2 of the 3 come back. */
	@Test
	void takesAReturnOffSalesStockAndWhatIsOwed() throws Exception {
		send(lakshmi, put("/api/products/" + murukku), "{\"name\":\"Murukku\",\"price\":30,\"cost\":20,\"stock\":15}")
			.andExpect(status().isOk());
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%1$d,"quantity":1,"amount":30,"customer":"Devi","owed":30,"entryDate":"%2$s"},
				{"type":"SALE","productId":%1$d,"quantity":3,"amount":75,"customer":"Devi","owed":40}]}"""
			.formatted(murukku, LocalDate.now(ZoneId.of("Asia/Kolkata")).minusDays(2))).andExpect(status().isCreated());
		long sale = entries.findAll().stream().mapToLong(entry -> entry.getId()).max().orElseThrow();

		// Worth what Devi paid, not today's price.
		send(lakshmi, post("/api/entries/understand"), "{\"text\":\"devi returned 2 murukku\"}")
			.andExpect(jsonPath("$[0].type").value("RETURN"))
			.andExpect(jsonPath("$[0].customer").value("Devi"))
			.andExpect(jsonPath("$[0].amount").value(50))
			.andExpect(jsonPath("$[0].problems").isEmpty());
		String back = """
				{"lines":[{"type":"RETURN","productId":%d,"quantity":2,"amount":50,"customer":"devi","restocked":%s}]}""";
		send(lakshmi, post("/api/entries"), back.formatted(murukku, true)).andExpect(status().isCreated())
			.andExpect(jsonPath("$[0].takenOff").value(50));
		stockIs(13);
		// The sale it came from is cleared first, then the older one.
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$[0].amount").value(20))
			.andExpect(jsonPath("$[0].sales.length()").value(1))
			.andExpect(jsonPath("$[0].sales[0].owed").value(20));
		mvc.perform(get("/api/entries/" + sale + "/bill").session(lakshmi))
			.andExpect(jsonPath("$.returned[0].quantity").value(2))
			.andExpect(jsonPath("$.returned[0].amount").value(50))
			.andExpect(jsonPath("$.total").value(25))
			.andExpect(jsonPath("$.paid").value(25))
			.andExpect(jsonPath("$.due").value(0));
		mvc.perform(get("/api/entries/today").session(lakshmi)).andExpect(jsonPath("$.sales").value(25));
		mvc.perform(get("/api/entries/week").session(lakshmi))
			.andExpect(jsonPath("$.sales").value(55))
			.andExpect(jsonPath("$.returned").value(50))
			.andExpect(jsonPath("$.profit").value(15))
			.andExpect(jsonPath("$.best[0].quantity").value(2));
		mvc.perform(get("/api/entries/summary?months=3").session(lakshmi))
			.andExpect(jsonPath("$.total.sales").value(55))
			.andExpect(jsonPath("$.total.profit").value(15));

		// Damaged instead: nothing goes into stock, and what it cost to make is lost.
		long id = entries.findAll().stream().mapToLong(entry -> entry.getId()).max().orElseThrow();
		String line = back.formatted(murukku, false).replaceAll("^\\{\"lines\":\\[|]}$", "");
		send(lakshmi, put("/api/entries/" + id), line).andExpect(status().isOk())
			.andExpect(jsonPath("$.takenOff").value(50));
		stockIs(11);
		mvc.perform(get("/api/entries/week").session(lakshmi)).andExpect(jsonPath("$.profit").value(-25));

		// More than is owed: the rest is money to give back.
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"RETURN","productId":%d,"quantity":1,"amount":30,"customer":"Devi"}]}""".formatted(murukku))
			.andExpect(jsonPath("$[0].takenOff").value(20))
			.andExpect(jsonPath("$[0].restocked").value(true));
		mvc.perform(get("/api/entries/owed").session(lakshmi)).andExpect(jsonPath("$").isEmpty());

		// The sale it was taken off can't go first, and a return stays a return.
		send(lakshmi, delete("/api/entries/" + sale), "").andExpect(status().isConflict());
		send(lakshmi, put("/api/entries/" + id), line.replace("RETURN", "SALE")).andExpect(status().isBadRequest());
		send(lakshmi, delete("/api/entries/" + id), "").andExpect(status().isNoContent());
		stockIs(12);
		mvc.perform(get("/api/entries/owed").session(lakshmi)).andExpect(jsonPath("$[0].amount").value(50));
	}

	private void stockIs(int stock) throws Exception {
		mvc.perform(get("/api/products").session(lakshmi)).andExpect(jsonPath("$[0].stock").value(stock));
	}

	@Test
	void givesAReceiptForEachPayment() throws Exception {
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%1$d,"quantity":1,"amount":30,"customer":"Devi","owed":30},
				{"type":"SALE","productId":%1$d,"quantity":2,"amount":60,"customer":"Priya","owed":60},
				{"type":"SALE","productId":%1$d,"quantity":3,"amount":90,"customer":"Devi","owed":50},
				{"type":"PAYMENT","customer":"devi","amount":60},
				{"type":"PAYMENT","customer":"Devi","amount":20}]}""".formatted(murukku)).andExpect(status().isCreated());
		var saved = entries.findAll().stream().sorted(java.util.Comparator.comparing(entry -> entry.getId())).toList();
		String first = "/api/entries/" + saved.get(3).getId() + "/receipt";
		// The later payment doesn't change the first receipt.
		mvc.perform(get(first).session(lakshmi))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.number").value(saved.get(3).getId()))
			.andExpect(jsonPath("$.customer").value("Devi"))
			.andExpect(jsonPath("$.total").value(60))
			.andExpect(jsonPath("$.lines.length()").value(2))
			.andExpect(jsonPath("$.lines[0].owed").value(30))
			.andExpect(jsonPath("$.lines[1].owed").value(30))
			.andExpect(jsonPath("$.due").value(20));
		mvc.perform(get("/api/entries/" + saved.get(4).getId() + "/receipt").session(lakshmi))
			.andExpect(jsonPath("$.lines.length()").value(1))
			.andExpect(jsonPath("$.lines[0].owed").value(20))
			.andExpect(jsonPath("$.due").value(0));

		mvc.perform(get("/api/entries/" + saved.get(0).getId() + "/receipt").session(lakshmi))
			.andExpect(status().isNotFound());
		mvc.perform(get(first).session(signUp("9123456780"))).andExpect(status().isNotFound());

		// Recent records say what each payment was for, newest first.
		mvc.perform(get("/api/entries").session(lakshmi))
			.andExpect(jsonPath("$[0].paidFor.length()").value(1))
			.andExpect(jsonPath("$[0].paidFor[0].quantity").value(3))
			.andExpect(jsonPath("$[1].paidFor.length()").value(2))
			.andExpect(jsonPath("$[1].paidFor[0].item").value("Murukku"))
			.andExpect(jsonPath("$[2].paidFor").doesNotExist());
	}

	@Test
	void findsSchemesOnlyForSomeoneLoggedInWithEveryAnswer() throws Exception {
		String answers = """
				{"age":40,"livesInTamilNadu":true,"running":true,"work":"CROCHET","fiveYears":true,"hadSubsidy":false,"need":"UPTO_3L"}""";
		send(lakshmi, post("/api/schemes"), answers).andExpect(status().isOk())
			.andExpect(jsonPath("$[0].scheme").value("MUDRA"))
			.andExpect(jsonPath("$[1].reasons[0]").value("crochetAsk"))
			.andExpect(jsonPath("$[2].reasons[0]").value("onlyNew"));
		send(lakshmi, post("/api/schemes"), answers.replace("\"running\":true,", "")).andExpect(status().isBadRequest());
		send(new MockHttpSession(), post("/api/schemes"), answers).andExpect(status().isUnauthorized());
	}

	@Test
	void summarisesTheMonthsForALoan() throws Exception {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		// The last day of last month, which is always within the month she can record.
		LocalDate lastMonth = today.minusDays(today.getDayOfMonth());
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%1$d,"quantity":10,"amount":300,"entryDate":"%2$s"},
				{"type":"PURCHASE","itemName":"Oil","amount":100,"entryDate":"%2$s"},
				{"type":"SALE","productId":%1$d,"quantity":5,"amount":150}]}"""
			.formatted(murukku, lastMonth))
			.andExpect(status().isCreated());
		mvc.perform(get("/api/entries/summary").session(lakshmi))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.months.length()").value(3))
			.andExpect(jsonPath("$.months[1].month").value(java.time.YearMonth.from(lastMonth).toString()))
			.andExpect(jsonPath("$.months[1].sales").value(300))
			.andExpect(jsonPath("$.months[1].spending").value(100))
			.andExpect(jsonPath("$.months[2].sofar").value(true))
			.andExpect(jsonPath("$.months[2].sales").value(150))
			.andExpect(jsonPath("$.total.sales").value(450))
			// Only last month is a full month with records; this month is still going on.
			.andExpect(jsonPath("$.monthsAveraged").value(1))
			.andExpect(jsonPath("$.average.sales").value(300))
			.andExpect(jsonPath("$.yearSales").value(3600))
			.andExpect(jsonPath("$.firstRecord").value(lastMonth.toString()));
		mvc.perform(get("/api/entries/summary?months=13").session(lakshmi)).andExpect(status().isBadRequest());
	}

	@Test
	void summarisesTheWeek() throws Exception {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"MADE","productId":%1$d,"quantity":10},
				{"type":"SALE","productId":%1$d,"quantity":5,"amount":150,"customer":"Devi","owed":50},
				{"type":"SALE","productId":%1$d,"quantity":3,"amount":90,"entryDate":"%2$s"},
				{"type":"SALE","productId":%1$d,"quantity":4,"amount":100,"entryDate":"%3$s"},
				{"type":"SALE","productId":%1$d,"quantity":1,"amount":30,"entryDate":"%4$s"},
				{"type":"PURCHASE","itemName":"flour","amount":200}]}"""
			.formatted(murukku, today.minusDays(2), today.minusDays(10), today.minusDays(20)))
			.andExpect(status().isCreated());
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"PAYMENT","customer":"Devi","amount":20}]}""").andExpect(status().isCreated());

		mvc.perform(get("/api/entries/week").session(lakshmi))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.from").value(today.minusDays(6).toString()))
			.andExpect(jsonPath("$.to").value(today.toString()))
			.andExpect(jsonPath("$.sales").value(240))
			.andExpect(jsonPath("$.spending").value(200))
			// Eight murukku cost ₹18 each to make.
			.andExpect(jsonPath("$.profit").value(96))
			.andExpect(jsonPath("$.collected").value(20))
			.andExpect(jsonPath("$.toCollect").value(30))
			.andExpect(jsonPath("$.salesBefore").value(100))
			.andExpect(jsonPath("$.days.length()").value(7))
			.andExpect(jsonPath("$.days[4].sales").value(90))
			.andExpect(jsonPath("$.days[6].sales").value(150))
			.andExpect(jsonPath("$.days[6].spending").value(200))
			.andExpect(jsonPath("$.best[0].name").value("Murukku"))
			.andExpect(jsonPath("$.best[0].quantity").value(8))
			.andExpect(jsonPath("$.best[0].amount").value(240))
			.andExpect(jsonPath("$.words.en").value("In the last 7 days, you sold things worth ₹240."
					+ " That is 140% more than the week before. You spent ₹200, so ₹40 is left."
					+ " Your profit on what you sold is ₹96. Your best seller is Murukku. You sold 8, for ₹240."
					+ " You collected ₹20 from earlier sales. Customers still have to pay you ₹30."))
			.andExpect(jsonPath("$.words.ta").value("கடந்த 7 நாட்களில் ₹240-க்கு விற்றிருக்கிறீர்கள்."
					+ " இது முந்தைய வாரத்தைவிட 140 சதவீதம் அதிகம். ₹200 செலவு செய்தீர்கள். மீதி ₹40 இருக்கிறது."
					+ " விற்ற பொருட்களில் உங்கள் லாபம் ₹96. அதிகம் விற்ற பொருள் முறுக்கு. 8 விற்று ₹240 வந்தது."
					+ " முன்பு விற்றதற்கு ₹20 வசூலானது. வாடிக்கையாளர்கள் இன்னும் ₹30 தர வேண்டும்."));

		MockHttpSession meena = signUp("9123456782");
		mvc.perform(get("/api/entries/week").session(meena))
			.andExpect(jsonPath("$.sales").value(0))
			.andExpect(jsonPath("$.best.length()").value(0));
	}

	@Test
	void savesTheDayItHappened() throws Exception {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%d,"quantity":1,"amount":30,"entryDate":"%s"}]}"""
			.formatted(murukku, today.minusDays(1)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$[0].entryDate").value(today.minusDays(1).toString()));
		mvc.perform(get("/api/entries/today").session(lakshmi)).andExpect(jsonPath("$.sales").value(0));
		for (LocalDate wrong : new LocalDate[] { today.plusDays(1), today.minusDays(32) }) {
			send(lakshmi, post("/api/entries"), """
					{"lines":[{"type":"SALE","productId":%d,"quantity":1,"amount":30,"entryDate":"%s"}]}"""
				.formatted(murukku, wrong))
				.andExpect(status().isBadRequest());
		}
		assertThat(entries.count()).isOne();
	}

	@Test
	void advisesOnPrices() throws Exception {
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		mvc.perform(get("/api/pricing").session(lakshmi))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].productId").value(murukku))
			.andExpect(jsonPath("$[0].level").value("GOOD"))
			.andExpect(jsonPath("$[0].keeps").value(40))
			.andExpect(jsonPath("$[0].aim").value(26));

		// Ten for ₹200 is ₹20 each. One given away doesn't count.
		send(lakshmi, post("/api/entries"), """
				{"lines":[{"type":"SALE","productId":%1$d,"quantity":10,"amount":200,"entryDate":"%2$s"},
				{"type":"SALE","productId":%1$d,"quantity":1,"amount":0}]}""".formatted(murukku, today.minusDays(29)))
			.andExpect(status().isCreated());
		mvc.perform(get("/api/pricing").session(lakshmi))
			.andExpect(jsonPath("$[0].level").value("SOLD_LOW"))
			.andExpect(jsonPath("$[0].soldFor").value(20));

		// Saving without a new price changes nothing. With one, the old sales no longer count against her.
		send(lakshmi, put("/api/products/" + murukku), product("Murukku", 30).replace("\"cost\":1,", "\"cost\":18,")).andExpect(status().isOk());
		mvc.perform(get("/api/pricing").session(lakshmi)).andExpect(jsonPath("$[0].level").value("SOLD_LOW"));
		send(lakshmi, put("/api/products/" + murukku), product("Murukku", 35).replace("\"cost\":1,", "\"cost\":18,")).andExpect(status().isOk());
		mvc.perform(get("/api/pricing").session(lakshmi)).andExpect(jsonPath("$[0].level").value("GOOD"));

		mvc.perform(get("/api/pricing").session(signUp("9123456782"))).andExpect(jsonPath("$.length()").value(0));
		mvc.perform(get("/api/pricing")).andExpect(status().isUnauthorized());
	}

	@Test
	void rejectsBadProducts() throws Exception {
		send(lakshmi, post("/api/products"), product("murukku", 1)).andExpect(status().isConflict());
		send(lakshmi, post("/api/products"), product("Laddu", -1)).andExpect(status().isBadRequest());
	}

	@Test
	void ownersCannotReachEachOthersRecords() throws Exception {
		send(lakshmi, post("/api/entries"), sale(murukku)).andExpect(status().isCreated());
		MockHttpSession meena = signUp("9123456780");

		mvc.perform(get("/api/products").session(meena)).andExpect(jsonPath("$.length()").value(0));
		mvc.perform(get("/api/entries").session(meena)).andExpect(jsonPath("$.length()").value(0));
		mvc.perform(get("/api/entries/today").session(meena)).andExpect(jsonPath("$.sales").value(0));
		send(meena, post("/api/entries/understand"), "{\"text\":\"sold 10 murukku\"}")
			.andExpect(jsonPath("$[0].productId").isEmpty());
		send(meena, put("/api/products/" + murukku), product("Stolen", 1)).andExpect(status().isNotFound());
		send(meena, post("/api/entries"), sale(murukku)).andExpect(status().isBadRequest());
		assertStock("24");
		assertThat(products.findById(murukku).orElseThrow().getName()).isEqualTo("Murukku");

		// Both may sell murukku.
		send(meena, post("/api/products"), product("Murukku", 1)).andExpect(status().isCreated());
	}

	@Test
	void everythingPrivateNeedsLogin() throws Exception {
		for (String url : new String[] { "/api/account", "/api/products", "/api/entries", "/api/entries/today" }) {
			mvc.perform(get(url)).andExpect(status().isUnauthorized());
		}
		send(new MockHttpSession(), post("/api/entries"), sale(murukku)).andExpect(status().isUnauthorized());
		for (String url : new String[] { "/app.js", "/style.css", "/logo.svg", "/manifest.json", "/icon-180.png",
				"/icon-192.png", "/icon-512.png", "/icon-maskable.png", "/waves.svg", "/kolam.svg",
				"/scheme-kkt.svg", "/scheme-mudra.svg", "/scheme-pmfme.svg", "/scheme-twees.svg",
				"/comfortaa.woff2", "/comfortaa-licence.txt" }) {
			mvc.perform(get(url)).andExpect(status().isOk());
		}
	}

	@Test
	void refusesRequestsFromOtherSites() throws Exception {
		mvc.perform(post("/api/entries").session(lakshmi)
			.contentType(MediaType.APPLICATION_JSON)
			.content(sale(murukku))).andExpect(status().isForbidden());
	}

	@Test
	void logsInAndOut() throws Exception {
		MockHttpSession session = new MockHttpSession();
		logIn(session, "+91 98765 43210", PIN).andExpect(status().isOk())
			.andExpect(jsonPath("$.mobile").value("9876543210"))
			.andExpect(content().string(not(containsString("$2"))));
		MockHttpSession signedIn = (MockHttpSession) logIn(new MockHttpSession(), "9876543210", PIN).andReturn()
			.getRequest()
			.getSession(false);
		mvc.perform(get("/api/account").session(signedIn)).andExpect(status().isOk());
		mvc.perform(post("/api/account/logout").session(signedIn).with(csrf())).andExpect(status().isNoContent());
		assertThat(signedIn.isInvalid()).isTrue();
	}

	@Test
	void locksAfterFiveWrongPins() throws Exception {
		logIn(new MockHttpSession(), "9000000000", PIN).andExpect(status().isUnauthorized());
		for (int i = 0; i < 4; i++) {
			logIn(new MockHttpSession(), "9876543210", "000001").andExpect(status().isUnauthorized());
		}
		logIn(new MockHttpSession(), "9876543210", "000001").andExpect(status().isTooManyRequests());
		logIn(new MockHttpSession(), "9876543210", PIN).andExpect(status().isTooManyRequests());
	}

	@Test
	void rejectsBadSignUps() throws Exception {
		signUpWith("098765 43210", PIN).andExpect(status().isConflict());
		signUpWith("12345", PIN).andExpect(status().isBadRequest());
		for (String pin : new String[] { "123456", "654321", "777777", "12345", "abcdef" }) {
			signUpWith("9000000001", pin).andExpect(status().isBadRequest());
		}
		assertThat(accounts.count()).isEqualTo(1);
	}

	@Test
	void changesProfileAndPin() throws Exception {
		send(lakshmi, put("/api/account"), "{\"name\":\"Lakshmi S\",\"businessName\":\"Lakshmi Snacks\"}")
			.andExpect(jsonPath("$.businessName").value("Lakshmi Snacks"));
		send(lakshmi, put("/api/account/pin"), "{\"currentPin\":\"000001\",\"newPin\":\"739164\"}")
			.andExpect(status().isUnprocessableContent());
		send(lakshmi, put("/api/account/pin"), "{\"currentPin\":\"" + PIN + "\",\"newPin\":\"739164\"}")
			.andExpect(status().isNoContent());
		logIn(new MockHttpSession(), "9876543210", PIN).andExpect(status().isUnauthorized());
		logIn(new MockHttpSession(), "9876543210", "739164").andExpect(status().isOk());
	}

	@Test
	void correctsASavedRecord() throws Exception {
		long id = saveOne("{\"type\":\"SALE\",\"productId\":%d,\"quantity\":10,\"amount\":300}".formatted(murukku));
		assertStock("15");
		// Her cost has gone up since, but this sale was made at the old one.
		send(lakshmi, put("/api/products/" + murukku), "{\"name\":\"Murukku\",\"price\":30,\"cost\":20,\"stock\":15}")
			.andExpect(status().isOk());
		send(lakshmi, put("/api/entries/" + id),
				"{\"type\":\"SALE\",\"productId\":%d,\"quantity\":6,\"amount\":180}".formatted(murukku))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.unitCost").value(18));
		assertStock("19");
		mvc.perform(get("/api/entries/today").session(lakshmi)).andExpect(jsonPath("$.sales").value(180));

		// It was a batch she made, not a sale.
		send(lakshmi, put("/api/entries/" + id),
				"{\"type\":\"MADE\",\"productId\":%d,\"quantity\":6}".formatted(murukku)).andExpect(status().isOk());
		assertStock("31");
		mvc.perform(get("/api/entries/today").session(lakshmi)).andExpect(jsonPath("$.sales").value(0));

		send(lakshmi, put("/api/entries/" + id), "{\"type\":\"MADE\",\"productId\":%d}".formatted(murukku))
			.andExpect(status().isBadRequest());
		send(lakshmi, put("/api/entries/" + id), "{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":5}")
			.andExpect(status().isBadRequest());
		assertStock("31");
	}

	@Test
	void deletesASavedRecord() throws Exception {
		long id = saveOne("{\"type\":\"SALE\",\"productId\":%d,\"quantity\":10,\"amount\":300}".formatted(murukku));
		MockHttpSession meena = signUp("9123456780");
		send(meena, delete("/api/entries/" + id), "").andExpect(status().isNotFound());
		send(meena, put("/api/entries/" + id), "{\"type\":\"PURCHASE\",\"itemName\":\"x\",\"amount\":1}")
			.andExpect(status().isNotFound());
		assertStock("15");
		send(lakshmi, delete("/api/entries/" + id), "").andExpect(status().isNoContent());
		assertStock("25");
		assertThat(entries.count()).isZero();
	}

	@Test
	void keepsPaymentsRightWhenASaleChanges() throws Exception {
		String owing = "{\"type\":\"SALE\",\"productId\":%d,\"quantity\":5,\"amount\":150,\"customer\":\"Devi\",\"owed\":%d}";
		long sale = saveOne(owing.formatted(murukku, 100));
		long payment = saveOne("{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":60}");

		// Devi has paid 60 towards this, so it can't go, or be for less than that.
		send(lakshmi, delete("/api/entries/" + sale), "").andExpect(status().isConflict());
		send(lakshmi, put("/api/entries/" + sale), owing.formatted(murukku, 50)).andExpect(status().isConflict());
		assertStock("20");
		send(lakshmi, put("/api/entries/" + sale), owing.formatted(murukku, 80)).andExpect(status().isOk());
		mvc.perform(get("/api/entries/owed").session(lakshmi)).andExpect(jsonPath("$[0].amount").value(20));

		send(lakshmi, put("/api/entries/" + payment), "{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":81}")
			.andExpect(status().isBadRequest());
		send(lakshmi, put("/api/entries/" + payment), "{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":80}")
			.andExpect(status().isOk());
		mvc.perform(get("/api/entries/owed").session(lakshmi)).andExpect(jsonPath("$.length()").value(0));

		send(lakshmi, delete("/api/entries/" + payment), "").andExpect(status().isNoContent());
		send(lakshmi, delete("/api/entries/" + sale), "").andExpect(status().isNoContent());
		assertStock("25");
	}

	@Test
	void showsOlderRecords() throws Exception {
		for (int i = 0; i < 25; i++) {
			send(lakshmi, post("/api/entries"), sale(murukku)).andExpect(status().isCreated());
		}
		mvc.perform(get("/api/entries").session(lakshmi)).andExpect(jsonPath("$.length()").value(20));
		mvc.perform(get("/api/entries?limit=41").session(lakshmi)).andExpect(jsonPath("$.length()").value(25));
		mvc.perform(get("/api/entries?limit=0").session(lakshmi)).andExpect(status().isBadRequest());
	}

	@Test
	void filtersRecords() throws Exception {
		Long vadai = products.save(new Product(accounts.findByMobile("9876543210").orElseThrow(), "Vadai", null,
				new BigDecimal("10"), new BigDecimal("5"), new BigDecimal("50"))).getId();
		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
		long old = saveOne("""
				{"type":"SALE","productId":%d,"quantity":1,"amount":30,"customer":"Devi","owed":30,"entryDate":"%s"}"""
			.formatted(murukku, today.minusDays(10)));
		long tamil = saveOne("""
				{"type":"SALE","productId":%d,"quantity":2,"amount":20,"customer":"தேவி"}""".formatted(vadai));
		long meena = saveOne("""
				{"type":"SALE","productId":%d,"quantity":1,"amount":30,"customer":"Meena"}""".formatted(murukku));
		long flour = saveOne("{\"type\":\"PURCHASE\",\"itemName\":\"flour\",\"amount\":120}");
		long made = saveOne("{\"type\":\"MADE\",\"productId\":%d,\"quantity\":4}".formatted(murukku));
		long paid = saveOne("{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":30}");

		assertFiltered("", paid, made, flour, meena, tamil, old);
		assertFiltered("type=SALE", meena, tamil, old);
		assertFiltered("type=PURCHASE", flour);
		assertFiltered("type=PAYMENT", paid);
		assertFiltered("productId=" + murukku, made, meena, old);
		assertFiltered("from=" + today, paid, made, flour, meena, tamil);
		assertFiltered("to=" + today.minusDays(1), old);
		assertFiltered("from=" + today.minusDays(10) + "&to=" + today.minusDays(10), old);
		// Either spelling finds both, and the limit counts only what matches.
		assertFiltered("customer=Devi", paid, tamil, old);
		assertFiltered("customer=தேவி", paid, tamil, old);
		assertFiltered("customer=Devi&limit=2", paid, tamil);
		assertFiltered("type=SALE&limit=1", meena);
		assertFiltered("type=SALE&customer=Devi&productId=" + murukku, old);
		assertFiltered("customer=Nobody");
		mvc.perform(get("/api/entries?type=PAYMENT").session(lakshmi))
			.andExpect(jsonPath("$[0].paidFor.length()").value(1));
		mvc.perform(get("/api/entries?type=NONSENSE").session(lakshmi)).andExpect(status().isBadRequest());
		mvc.perform(get("/api/entries?from=yesterday").session(lakshmi)).andExpect(status().isBadRequest());

		mvc.perform(get("/api/entries/customers").session(lakshmi))
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0]").value("Meena"))
			.andExpect(jsonPath("$[1]").value("தேவி"));
		MockHttpSession other = signUp("9876543211");
		mvc.perform(get("/api/entries/customers").session(other)).andExpect(jsonPath("$.length()").value(0));
		mvc.perform(get("/api/entries?productId=" + murukku).session(other)).andExpect(jsonPath("$.length()").value(0));
	}

	private void assertFiltered(String query, Long... expected) throws Exception {
		String found = mvc.perform(get("/api/entries?" + query).session(lakshmi))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		assertThat(JsonPath.<List<Integer>>read(found, "$[*].id").stream().map(Integer::longValue))
			.as(query)
			.containsExactly(expected);
	}

	@Test
	void knowsACustomerInEitherAlphabet() throws Exception {
		saveOne("""
				{"type":"SALE","productId":%d,"quantity":5,"amount":150,"customer":"Devi","owed":100}""".formatted(murukku));
		saveOne("""
				{"type":"SALE","productId":%d,"quantity":1,"amount":30,"customer":"தேவி","owed":30}""".formatted(murukku));
		mvc.perform(get("/api/entries/owed").session(lakshmi))
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].customer").value("தேவி"))
			.andExpect(jsonPath("$[0].amount").value(130));
		// She types the other spelling, and the payment is offered under the name in her records.
		send(lakshmi, post("/api/entries/understand"), "{\"text\":\"Devi paid 130\"}")
			.andExpect(jsonPath("$[0].type").value("PAYMENT"))
			.andExpect(jsonPath("$[0].customer").value("தேவி"));
		long payment = saveOne("{\"type\":\"PAYMENT\",\"customer\":\"Devi\",\"amount\":130}");
		mvc.perform(get("/api/entries/" + payment + "/receipt").session(lakshmi))
			.andExpect(jsonPath("$.lines.length()").value(2))
			.andExpect(jsonPath("$.due").value(0));
	}

	private long saveOne(String line) throws Exception {
		String saved = send(lakshmi, post("/api/entries"), "{\"lines\":[" + line + "]}").andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();
		return ((Number) JsonPath.read(saved, "$[0].id")).longValue();
	}

	@Test
	void resetsAForgottenPin() throws Exception {
		String signedUp = signUpWith("9123456781", PIN).andExpect(jsonPath("$.hasRecoveryCode").value(true))
			.andReturn()
			.getResponse()
			.getContentAsString();
		String code = JsonPath.read(signedUp, "$.recoveryCode");
		assertThat(code).matches("[0-9]{12}");
		// Shown once, then never again.
		mvc.perform(get("/api/account").session(lakshmi)).andExpect(jsonPath("$.recoveryCode").doesNotExist());

		// Locked out by wrong PINs, the code still works, with the spaces it is shown with.
		for (int i = 0; i < 5; i++) {
			logIn(new MockHttpSession(), "9123456781", "000001");
		}
		reset("9123456781", code, "123456").andExpect(status().isBadRequest());
		reset("9123456781", "000000000000", "739164").andExpect(status().isUnauthorized());
		reset("9000000000", code, "739164").andExpect(status().isUnauthorized());
		String after = reset("9123456781", code.substring(0, 4) + " " + code.substring(4), "739164")
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		logIn(new MockHttpSession(), "9123456781", PIN).andExpect(status().isUnauthorized());
		logIn(new MockHttpSession(), "9123456781", "739164").andExpect(status().isOk());
		// Each code works once.
		reset("9123456781", code, "482915").andExpect(status().isUnauthorized());
		reset("9123456781", JsonPath.read(after, "$.recoveryCode"), "482915").andExpect(status().isOk());
	}

	@Test
	void locksAfterFiveWrongRecoveryCodes() throws Exception {
		for (int i = 0; i < 4; i++) {
			reset("9876543210", "000000000000", "739164").andExpect(status().isUnauthorized());
		}
		reset("9876543210", "000000000000", "739164").andExpect(status().isTooManyRequests());
		// Someone guessing codes can't keep her from logging in.
		logIn(new MockHttpSession(), "9876543210", PIN).andExpect(status().isOk());
	}

	@Test
	void givesANewRecoveryCodeOnlyForHerPin() throws Exception {
		send(new MockHttpSession(), post("/api/account/recovery-code"), "{\"pin\":\"" + PIN + "\"}")
			.andExpect(status().isUnauthorized());
		send(lakshmi, post("/api/account/recovery-code"), "{\"pin\":\"000001\"}")
			.andExpect(status().isUnprocessableContent())
			.andExpect(jsonPath("$.recoveryCode").doesNotExist());
		String given = send(lakshmi, post("/api/account/recovery-code"), "{\"pin\":\"" + PIN + "\"}")
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		reset("9876543210", JsonPath.read(given, "$.recoveryCode"), "739164").andExpect(status().isOk());
	}

	private ResultActions reset(String mobile, String code, String newPin) throws Exception {
		return send(new MockHttpSession(), post("/api/account/reset"),
				"{\"mobile\":\"%s\",\"code\":\"%s\",\"newPin\":\"%s\"}".formatted(mobile, code, newPin));
	}

	private MockHttpSession signUp(String mobile) throws Exception {
		return (MockHttpSession) signUpWith(mobile, PIN).andExpect(status().isCreated())
			.andReturn()
			.getRequest()
			.getSession(false);
	}

	private ResultActions signUpWith(String mobile, String pin) throws Exception {
		return send(new MockHttpSession(), post("/api/account/signup"), """
				{"mobile":"%s","pin":"%s","name":"Test owner","businessName":"Test snacks"}""".formatted(mobile, pin));
	}

	private ResultActions logIn(MockHttpSession session, String mobile, String pin) throws Exception {
		return send(session, post("/api/account/login"),
				"{\"mobile\":\"%s\",\"pin\":\"%s\"}".formatted(mobile, pin));
	}

	private ResultActions send(MockHttpSession session, MockHttpServletRequestBuilder request, String json)
			throws Exception {
		return mvc
			.perform(request.session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static String product(String name, int price) {
		return "{\"name\":\"%s\",\"price\":%d,\"cost\":1,\"stock\":0}".formatted(name, price);
	}

	private static String sale(Long productId) {
		return "{\"lines\":[{\"type\":\"SALE\",\"productId\":%d,\"quantity\":1,\"amount\":30}]}".formatted(productId);
	}

	private void assertStock(String expected) {
		assertThat(products.findById(murukku).orElseThrow().getStock()).isEqualByComparingTo(expected);
	}

}
