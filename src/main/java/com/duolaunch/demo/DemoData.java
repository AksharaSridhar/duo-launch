package com.duolaunch.demo;

import com.duolaunch.account.Account;
import com.duolaunch.account.AccountRepository;
import com.duolaunch.entry.EntryController.Line;
import com.duolaunch.entry.EntryService;
import com.duolaunch.entry.EntryType;
import com.duolaunch.entry.LedgerEntryRepository;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductPhoto;
import com.duolaunch.product.ProductPhotoRepository;
import com.duolaunch.product.ProductRepository;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * A demo account with four months of a crochet business, for showing the app. The last three weeks are written
 * out day by day; the months before follow a weekly pattern that grows a little, for the loan summary. Only runs when
 * {@code duo.demo.enabled=true}. Each start deletes that one account and makes it again, so the records always end
 * today. No other account is touched.
 */
@Component
@ConditionalOnProperty(name = "duo.demo.enabled", havingValue = "true")
class DemoData implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DemoData.class);

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

	private final AccountRepository accounts;

	private final ProductRepository products;

	private final ProductPhotoRepository photos;

	private final LedgerEntryRepository entries;

	private final EntryService service;

	private final PasswordEncoder encoder;

	private final String mobile;

	private final String pin;

	DemoData(AccountRepository accounts, ProductRepository products, ProductPhotoRepository photos, LedgerEntryRepository entries,
			EntryService service, PasswordEncoder encoder, @Value("${duo.demo.mobile}") String mobile,
			@Value("${duo.demo.pin}") String pin) {
		this.accounts = accounts;
		this.products = products;
		this.photos = photos;
		this.entries = entries;
		this.service = service;
		this.encoder = encoder;
		this.mobile = mobile;
		this.pin = pin;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		// Pictures added to the demo account stay, so real ones can be put in for a video.
		Map<String, byte[]> pictures = new HashMap<>();
		accounts.findByMobile(mobile).ifPresent(old -> {
			entries.deleteAll(entries.findByOwnerIdAndEntryDateBetween(old.getId(), LocalDate.of(2000, 1, 1), LocalDate.of(2100, 1, 1)));
			List<Product> before = products.findByOwnerIdOrderByName(old.getId());
			before.forEach(product -> photos.findById(product.getId()).ifPresent(photo -> {
				pictures.put(product.getName(), photo.getJpeg());
				photos.delete(photo);
			}));
			products.deleteAll(before);
			accounts.delete(old);
			accounts.flush();
		});
		Account kavya = accounts.saveAndFlush(new Account(mobile, "Kavya", "Kavya Crochet", encoder.encode(pin)));
		// The coaster set earns too little, to show pricing advice.
		Map<String, Long> ids = Map.of(
				"bag", product(kavya, "Crochet bag", "குரோஷே பை", 450, 150, 11),
				"chain", product(kavya, "Key chain", "கீ செயின்", 80, 25, 27),
				"coaster", product(kavya, "Coaster set", "கோஸ்டர் செட்", 250, 200, 3),
				"cap", product(kavya, "Baby cap", "குழந்தை தொப்பி", 300, 100, 6));
		ids.forEach((name, id) -> {
			Product product = products.findById(id).orElseThrow();
			photos.save(new ProductPhoto(id, pictures.getOrDefault(product.getName(), drawing(name))));
			product.photoChanged(true);
		});
		LocalDate today = LocalDate.now(INDIA);
		Days history = new Days(ids, today);
		for (int ago = 120; ago >= 21; ago--) {
			boolean earlier = ago > 70;
			switch (ago % 7) {
				case 0 -> history.on(ago, "sold a bag for ₹450").sold("bag", 1, 450);
				case 1 -> history.on(ago, "sold 4 key chains for ₹320").sold("chain", 4, 320).made("chain", 4);
				case 2 -> {
					if (ago % 14 == 2) {
						history.on(ago, "bought yarn for ₹700").spent("Yarn", 700);
					}
					else {
						history.on(ago, "sold a coaster set for ₹250").sold("coaster", 1, 250);
					}
				}
				case 3 -> history.on(ago, "sold a baby cap for ₹300").sold("cap", 1, 300);
				case 4 -> {
					if (!earlier) {
						history.on(ago, "sold 3 key chains for ₹240").sold("chain", 3, 240);
					}
				}
				case 5 -> history.on(ago, "courier ₹150, sold a bag for ₹450").spent("Courier", 150).sold("bag", 1, 450);
				default -> {
					if (!earlier || ago % 14 == 6) {
						history.on(ago, "sold a coaster set for ₹250").sold("coaster", 1, 250);
					}
				}
			}
			if (ago % 30 == 15) {
				history.on(ago, "current bill ₹400").spent("Current bill", 400);
			}
		}
		for (Day day : history.all) {
			service.addHistory(kavya.getId(), day.said, day.lines);
		}

		Days days = new Days(ids, today);

		// Two weeks before this one.
		days.on(20, "3 பை பின்னினேன், ஒரு பை 450 ரூபாய்க்கு வித்தேன்").made("bag", 3).sold("bag", 1, 450);
		days.on(19, "sold 4 key chains for ₹320, bought yarn for ₹600").sold("chain", 4, 320).spent("Yarn", 600);
		days.on(18, "ஒரு கோஸ்டர் செட் 250 ரூபாய்க்கு வித்தேன்").sold("coaster", 1, 250);
		days.on(17, "made 10 key chains").made("chain", 10);
		days.on(16, "Devi 2 bags vaanginaa ₹900").sold("bag", 2, 900, "Devi", 0);
		days.on(15, "கரண்ட் பில் 400 ரூபாய் கட்டினேன்").spent("Current bill", 400);
		days.on(14, "sold a baby cap for ₹300").sold("cap", 1, 300);
		days.on(13, "ஒரு பை 450, 3 கீ செயின் 240 ரூபாய்க்கு வித்தேன்").sold("bag", 1, 450).sold("chain", 3, 240);
		days.on(12, "bought yarn for ₹900").spent("Yarn", 900);
		days.on(11, "Lakshmi 2 coaster sets vaanginaa ₹500, innum ₹250 kudukala")
			.sold("coaster", 2, 500, "Lakshmi", 250);
		days.on(10, "4 பை பின்னினேன், 2 தொப்பி 600 ரூபாய்க்கு வித்தேன்").made("bag", 4).sold("cap", 2, 600);
		days.on(9, "sold 5 key chains for ₹400").sold("chain", 5, 400);
		days.on(8, "courier ₹150, sold a bag for ₹450").spent("Courier", 150).sold("bag", 1, 450);
		days.on(7, "ஒரு கோஸ்டர் செட் 250 ரூபாய்க்கு வித்தேன்").sold("coaster", 1, 250);

		// This week: mostly good days, a big yarn order and a day of bills that cost more than that day's sales.
		days.on(6, "Priya 2 bags vaanginaa ₹900, ₹400 baaki; 2 key chains ₹160")
			.sold("bag", 2, 900, "Priya", 400)
			.sold("chain", 2, 160);
		days.on(5, "bought yarn for ₹1200 and hooks for ₹150, sold 2 key chains for ₹160")
			.spent("Yarn", 1200)
			.spent("Hooks", 150)
			.sold("chain", 2, 160);
		days.on(4, "2 தொப்பி 600, ஒரு கோஸ்டர் செட் 250 வித்தேன். லக்ஷ்மி 250 கொடுத்தா")
			.sold("cap", 2, 600)
			.sold("coaster", 1, 250)
			.paid("Lakshmi", 250);
		days.on(3, "made 4 coaster sets, Aishwarya bought a bag for ₹450, will pay later")
			.made("coaster", 4)
			.sold("bag", 1, 450, "Aishwarya", 450);
		days.on(2, "courier ₹200, current bill ₹450 kattinen, 3 key chains ₹240 vithen")
			.spent("Courier", 200)
			.spent("Current bill", 450)
			.sold("chain", 3, 240);
		days.on(1, "Devi 3 bags vaanginaa ₹1350, innum ₹600 tharala; baby cap ₹300")
			.sold("bag", 3, 1350, "Devi", 600)
			.sold("cap", 1, 300);
		// It comes off what Devi owes, and her bill shows it.
		days.on(1, "தேவி ஒரு பை திருப்பி கொடுத்தா").returned("bag", 1, 450, "Devi");
		days.on(0, "4 கீ செயின் 320 ரூபாய்க்கு வித்தேன், பிரியா 200 கொடுத்தா, நூல் 120 ரூபாய்")
			.sold("chain", 4, 320)
			.paid("Priya", 200)
			.spent("Thread", 120);

		for (Day day : days.all) {
			service.confirm(kavya.getId(), day.said, day.lines);
		}
		log.info("Demo account is ready with {} days of records; its login is set by duo.demo.mobile and duo.demo.pin",
				history.all.size() + days.all.size());
	}

	private static byte[] drawing(String name) {
		try (InputStream file = DemoData.class.getResourceAsStream("/demo/" + name + ".jpg")) {
			return file.readAllBytes();
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private Long product(Account owner, String name, String tamilName, int price, int cost, int stock) {
		return products
			.save(new Product(owner, name, tamilName, BigDecimal.valueOf(price), BigDecimal.valueOf(cost),
					BigDecimal.valueOf(stock)))
			.getId();
	}

	private record Day(String said, List<Line> lines) {
	}

	/** Builds each day's sentence and the lines she confirmed for it. */
	private static final class Days {

		private final Map<String, Long> ids;

		private final LocalDate today;

		private final List<Day> all = new ArrayList<>();

		private LocalDate date;

		private Days(Map<String, Long> ids, LocalDate today) {
			this.ids = ids;
			this.today = today;
		}

		Days on(int daysAgo, String said) {
			date = today.minusDays(daysAgo);
			all.add(new Day(said, new ArrayList<>()));
			return this;
		}

		Days made(String product, int quantity) {
			return add(new Line(EntryType.MADE, ids.get(product), null, BigDecimal.valueOf(quantity), null, null, null,
					null, date, null));
		}

		Days sold(String product, int quantity, int amount) {
			return sold(product, quantity, amount, null, 0);
		}

		Days sold(String product, int quantity, int amount, String customer, int owed) {
			return add(new Line(EntryType.SALE, ids.get(product), null, BigDecimal.valueOf(quantity), null,
					BigDecimal.valueOf(amount), customer, owed > 0 ? BigDecimal.valueOf(owed) : null, date, null));
		}

		Days spent(String item, int amount) {
			return add(new Line(EntryType.PURCHASE, null, item, null, null, BigDecimal.valueOf(amount), null, null, date,
					null));
		}

		Days paid(String customer, int amount) {
			return add(new Line(EntryType.PAYMENT, null, null, null, null, BigDecimal.valueOf(amount), customer, null,
					date, null));
		}

		Days returned(String product, int quantity, int amount, String customer) {
			return add(new Line(EntryType.RETURN, ids.get(product), null, BigDecimal.valueOf(quantity), null,
					BigDecimal.valueOf(amount), customer, null, date, true));
		}

		private Days add(Line line) {
			all.getLast().lines().add(line);
			return this;
		}

	}

}
