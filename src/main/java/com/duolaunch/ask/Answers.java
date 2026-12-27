package com.duolaunch.ask;

import static com.duolaunch.entry.WeekInWords.rupees;

import com.duolaunch.ask.Answer.Words;
import com.duolaunch.entry.EntryService;
import com.duolaunch.entry.EntryService.Item;
import com.duolaunch.entry.EntryService.Owed;
import com.duolaunch.entry.EntryService.Seller;
import com.duolaunch.entry.EntryService.Totals;
import com.duolaunch.entry.WeekInWords;
import com.duolaunch.pricing.PriceAdvice;
import com.duolaunch.pricing.PriceAdvice.Level;
import com.duolaunch.pricing.PricingService;
import com.duolaunch.product.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Writes every answer from her records, with fixed sentences. No AI writes a word or a number of it. */
@Component
class Answers {

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

	/** What sells, and what to make more of, is judged on this many days. */
	private static final int LATELY = 30;

	/** She should have this many days' worth of what sells. A rule of thumb. */
	private static final int ENOUGH_FOR = 14;

	private final EntryService entries;

	private final PricingService pricing;

	Answers(EntryService entries, PricingService pricing) {
		this.entries = entries;
		this.pricing = pricing;
	}

	Words answer(Long ownerId, Question question, List<Product> products) {
		boolean aboutMoney = switch (question.topic()) {
			case PROFIT, SALES, SPENDING, LEFT_OVER, BEST_SELLER -> true;
			default -> false;
		};
		if (aboutMoney && question.period() == Period.OTHER) {
			return new Words().say(
					"I can tell you about today, yesterday, the last 7 days, last week, this month or last month. Please ask about one of those.",
					"இன்று, நேற்று, கடந்த 7 நாட்கள், போன வாரம், இந்த மாதம், போன மாதம் பற்றிச் சொல்ல முடியும். இவற்றில் ஒன்றைக் கேளுங்கள்.");
		}
		if (aboutMoney && question.customer() != null) {
			return new Words().say(
					"I can't work that out for one customer yet. I can tell you what each customer still owes you.",
					"ஒரு வாடிக்கையாளருக்கு மட்டும் இதைச் சொல்ல இப்போது முடியாது. யார் எவ்வளவு தர வேண்டும் என்று சொல்ல முடியும்.");
		}
		LocalDate today = LocalDate.now(INDIA);
		return switch (question.topic()) {
			case PROFIT, SALES, SPENDING, LEFT_OVER, BEST_SELLER -> money(question, products, today,
					entries.totals(ownerId, question.period().from(today), question.period().to(today)));
			case OWED -> owed(ownerId, question.customer());
			case I_OWE -> new Words().say(
					"I only keep what customers owe you, not what you owe others.",
					"வாடிக்கையாளர்கள் உங்களுக்குத் தர வேண்டியதை மட்டுமே நான் குறித்து வைக்கிறேன். நீங்கள் மற்றவர்களுக்குத் தர வேண்டியது என்னிடம் இல்லை.");
			case STOCK -> stock(question.product(), products);
			case LOW_STOCK -> lowStock(products);
			case PRICE -> price(ownerId, question.product(), products);
			case MAKE_MORE -> makeMore(products, entries.totals(ownerId, today.minusDays(LATELY - 1), today));
			case SCHEMES -> new Words().say(
					"I can check which government schemes may fit you. Answer 7 short questions to see them, with the reasons.",
					"உங்களுக்கு எந்த அரசுத் திட்டங்கள் பொருந்தலாம் என்று பார்க்கலாம். 7 சிறிய கேள்விகளுக்குப் பதில் சொன்னால், காரணத்துடன் காட்டுகிறேன்.")
				.go("schemes");
			case LOAN -> new Words().say(
					"I can make a summary of your business for the bank, month by month, to print or share. The bank decides on the loan.",
					"வங்கிக்குக் காட்ட, உங்கள் தொழிலின் மாதவாரிக் கணக்கைத் தயாராக வைத்திருக்கிறேன். அச்சிடலாம், பகிரலாம். கடன் தருவதை வங்கிதான் முடிவு செய்யும்.")
				.go("loan");
			case MESSAGE -> new Words().say("Tell me what it is for, and I will write a message you can change and send.",
					"எதற்கு என்று சொல்லுங்கள். நீங்கள் மாற்றி அனுப்பும்படி ஒரு செய்தி எழுதித் தருகிறேன்.")
				.go("offer");
			case RECORD -> new Words().say(
					"That sounds like something to write down. I only answer questions here, so nothing is saved yet. Check and save it on the Records page.",
					"இது பதிவு செய்ய வேண்டியது போல இருக்கிறது. இங்கே கேள்விகளுக்கு மட்டுமே பதில் சொல்வேன், எதுவும் சேமிக்கவில்லை. பதிவுகள் பக்கத்தில் சரிபார்த்து சேமியுங்கள்.")
				.go("records");
			case HELP -> new Words().say(
					"Ask me about your sales, spending, profit, money customers owe you, stock, prices, what to make next, government schemes or a bank loan. I can also write a message for your customers.",
					"உங்கள் விற்பனை, செலவு, லாபம், வர வேண்டிய பணம், கையிருப்பு, விலை, அடுத்து என்ன செய்யலாம், அரசுத் திட்டங்கள், வங்கிக் கடன் பற்றிக் கேளுங்கள். வாடிக்கையாளர்களுக்குச் செய்தியும் எழுதித் தருவேன்.");
			case OTHER -> notMine();
		};
	}

	static Words notMine() {
		return new Words().say(
				"I can't answer that. I only know about your business: your sales, profit, stock, prices and what customers owe you. Try one of the questions below.",
				"இதற்கு என்னால் பதில் சொல்ல முடியாது. உங்கள் விற்பனை, லாபம், கையிருப்பு, விலை, வர வேண்டிய பணம் பற்றி மட்டுமே எனக்குத் தெரியும். கீழே உள்ள கேள்விகளில் ஒன்றைக் கேட்டுப் பாருங்கள்.");
	}

	private Words money(Question question, List<Product> products, LocalDate today, Totals totals) {
		String en = question.period().en(today);
		String ta = question.period().ta(today);
		Words words = new Words().go("week");
		BigDecimal sales = totals.sales();
		BigDecimal spent = totals.spending();
		if (question.topic() == Topic.SPENDING) {
			if (spent.signum() == 0) {
				return words.say(en + ", no spending was recorded.", ta + " செலவு எதுவும் பதிவாகவில்லை.");
			}
			words.say("%s, you spent %s in all.".formatted(en, rupees(spent)),
					"%s மொத்தம் %s செலவு செய்திருக்கிறீர்கள்.".formatted(ta, rupees(spent)));
			if (totals.bought().size() > 1) {
				Seller most = totals.bought().getFirst();
				words.say("The most went on %s: %s.".formatted(most.name(), rupees(most.amount())),
						"அதிகம் செலவானது %s: %s.".formatted(most.name(), rupees(most.amount())));
			}
			return words;
		}
		boolean aboutOne = question.product() != null && question.topic() != Topic.BEST_SELLER;
		boolean cameBack = totals.returned().signum() > 0 && question.topic() != Topic.BEST_SELLER && !aboutOne;
		if (cameBack && sales.signum() <= 0) {
			words.say("%s, you sold things worth %s, and things worth %s came back.".formatted(en,
					rupees(sales.add(totals.returned())), rupees(totals.returned())),
					"%s %s-க்கு விற்றீர்கள். %s மதிப்புள்ள பொருட்கள் திரும்பி வந்தன.".formatted(ta,
							rupees(sales.add(totals.returned())), rupees(totals.returned())));
			return spent.signum() == 0 || question.topic() != Topic.LEFT_OVER ? words
					: words.say("You also spent %s.".formatted(rupees(spent)), "%s செலவும் செய்தீர்கள்.".formatted(rupees(spent)));
		}
		if (question.topic() == Topic.LEFT_OVER && spent.signum() > 0) {
			BigDecimal left = sales.subtract(spent);
			words.say("%s, you sold things worth %s and spent %s.".formatted(en, rupees(sales), rupees(spent)),
					"%s %s-க்கு விற்று, %s செலவு செய்திருக்கிறீர்கள்.".formatted(ta, rupees(sales), rupees(spent)));
			if (cameBack) {
				afterReturns(totals, words);
			}
			if (left.signum() < 0) {
				words.say("You spent %s more than you sold.".formatted(rupees(left.negate())),
						"செலவு, விற்பனையைவிட %s அதிகம்.".formatted(rupees(left.negate())));
			}
			else {
				words.say("That leaves %s.".formatted(rupees(left)), "மீதி %s.".formatted(rupees(left)));
			}
			return words.say("This counts what you recorded, including sales not yet paid for.",
					"இது நீங்கள் பதிவு செய்த கணக்கு. இன்னும் பணம் வராத விற்பனையும் இதில் உண்டு.");
		}
		if (aboutOne) {
			return ofProduct(question, en, ta, totals, words);
		}
		if (totals.sold().isEmpty()) {
			return words.say(en + ", no sales were recorded.", ta + " விற்பனை எதுவும் பதிவாகவில்லை.");
		}
		Item top = totals.sold().getFirst();
		if (question.topic() == Topic.BEST_SELLER) {
			words.say("%s, your best seller was %s: %s sold, for %s.".formatted(en, top.name(), count(top.quantity()),
					rupees(top.amount())),
					"%s அதிகம் விற்ற பொருள் %s. %s விற்று %s வந்தது.".formatted(ta, tamil(top.name(), products),
							count(top.quantity()), rupees(top.amount())));
			List<Product> unsold = products.stream()
				.filter(product -> totals.sold().stream().noneMatch(item -> product.getId().equals(item.productId())))
				.toList();
			if (!unsold.isEmpty()) {
				words.say("Not sold in that time: %s.".formatted(names(unsold, Product::getName)),
						"இந்த நாட்களில் விற்காதவை: %s.".formatted(names(unsold, Answers::tamil)));
			}
			return words;
		}
		words.say("%s, you sold things worth %s.".formatted(en, rupees(sales)),
				"%s %s-க்கு விற்றிருக்கிறீர்கள்.".formatted(ta, rupees(sales)));
		if (cameBack) {
			afterReturns(totals, words);
		}
		if (question.topic() == Topic.PROFIT) {
			profit(totals.profit(), words);
			boolean unknownCost = totals.sold().stream().anyMatch(item -> products.stream()
				.anyMatch(product -> product.getId().equals(item.productId()) && product.getCost().signum() == 0));
			if (unknownCost) {
				words.say("Some of these have no cost yet, so the real profit is less.",
						"சில பொருட்களுக்குச் செலவு சேர்க்கவில்லை. அதனால் உண்மையான லாபம் இதைவிடக் குறைவு.");
			}
		}
		else if (question.topic() == Topic.LEFT_OVER) {
			words.say("No spending was recorded.", "செலவு எதுவும் பதிவாகவில்லை.");
		}
		else if (totals.sold().size() > 1) {
			words.say("The most came from %s: %s.".formatted(top.name(), rupees(top.amount())),
					"அதிகம் வந்தது %s: %s.".formatted(tamil(top.name(), products), rupees(top.amount())));
		}
		return words;
	}

	private static void afterReturns(Totals totals, Words words) {
		String returned = rupees(totals.returned());
		words.say("That is after taking off %s for things that came back.".formatted(returned),
				"திரும்பி வந்த %s மதிப்புள்ள பொருட்களைக் கழித்த கணக்கு இது.".formatted(returned));
	}

	private static Words ofProduct(Question question, String en, String ta, Totals totals, Words words) {
		Product product = question.product();
		Item item = totals.sold()
			.stream()
			.filter(sold -> product.getId().equals(sold.productId()))
			.findFirst()
			.orElse(null);
		if (item == null) {
			return words.say("%s, no sales of %s were recorded.".formatted(en, product.getName()),
					"%s %s விற்பனை எதுவும் பதிவாகவில்லை.".formatted(ta, tamil(product)));
		}
		words.say("%s, you sold %s of %s, for %s.".formatted(en, count(item.quantity()), product.getName(),
				rupees(item.amount())),
				"%s %s %s விற்று %s வந்தது.".formatted(ta, tamil(product), count(item.quantity()), rupees(item.amount())));
		if (question.topic() == Topic.PROFIT) {
			if (product.getCost().signum() == 0) {
				return words.say("Add what it costs you to make, to see the profit.",
						"லாபத்தைப் பார்க்க, இதைச் செய்ய ஆகும் செலவைச் சேர்க்கவும்.")
					.go("products");
			}
			profit(item.profit(), words);
		}
		return words;
	}

	private static void profit(BigDecimal profit, Words words) {
		if (profit.signum() < 0) {
			words.say("It cost %s more to make than you sold it for.".formatted(rupees(profit.negate())),
					"இதில் உங்களுக்கு %s நஷ்டம்.".formatted(rupees(profit.negate())));
		}
		else {
			words.say("Your profit on that is %s, after what it cost to make.".formatted(rupees(profit)),
					"செய்ய ஆன செலவு போக, உங்கள் லாபம் %s.".formatted(rupees(profit)));
		}
	}

	private Words owed(Long ownerId, String named) {
		Words words = new Words().go("records");
		if (named != null) {
			Optional<Owed> customer = entries.customerIn(ownerId, named);
			if (customer.isEmpty()) {
				return words.say("I found no customer called %s in your records.".formatted(named),
						"%s என்ற வாடிக்கையாளர் உங்கள் பதிவுகளில் இல்லை.".formatted(named),
						"I found no customer with that name in your records.",
						"அந்தப் பெயரில் வாடிக்கையாளர் உங்கள் பதிவுகளில் இல்லை.");
			}
			String name = customer.get().customer();
			if (customer.get().amount().signum() == 0) {
				return words.say(name + " has nothing left to pay you.", name + " உங்களுக்குத் தர வேண்டியது எதுவும் இல்லை.",
						"That customer has nothing left to pay you.", "அந்த வாடிக்கையாளர் தர வேண்டியது எதுவும் இல்லை.");
			}
			String amount = rupees(customer.get().amount());
			return words.say("%s still has to pay you %s.".formatted(name, amount),
					"%s இன்னும் %s தர வேண்டும்.".formatted(name, amount),
					"That customer still has to pay you %s.".formatted(amount),
					"அந்த வாடிக்கையாளர் இன்னும் %s தர வேண்டும்.".formatted(amount));
		}
		List<Owed> all = entries.owed(ownerId);
		if (all.isEmpty()) {
			return words.say("No customer owes you anything.", "யாரும் உங்களுக்குப் பணம் தர வேண்டியதில்லை.");
		}
		if (all.size() == 1) {
			return owed(ownerId, all.getFirst().customer());
		}
		String total = rupees(all.stream().map(Owed::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
		String each = all.stream()
			.limit(4)
			.map(owed -> owed.customer() + " " + rupees(owed.amount()))
			.collect(Collectors.joining(", "));
		int more = all.size() - 4;
		String en = "%d customers still have to pay you %s in all".formatted(all.size(), total);
		String ta = "%d வாடிக்கையாளர்கள் மொத்தம் %s தர வேண்டும்".formatted(all.size(), total);
		return words.say("%s: %s%s.".formatted(en, each, more > 0 ? " and %d more".formatted(more) : ""),
				"%s: %s%s.".formatted(ta, each, more > 0 ? ", இன்னும் %d பேர்".formatted(more) : ""), en + ".", ta + ".");
	}

	private static Words stock(Product product, List<Product> products) {
		Words words = new Words().go("products");
		if (products.isEmpty()) {
			return noProducts(words);
		}
		if (product == null) {
			List<Product> some = products.stream().limit(6).toList();
			words.say("In stock: %s.".formatted(some.stream()
				.map(one -> one.getName() + " " + count(one.getStock()))
				.collect(Collectors.joining(", "))),
					"கையிருப்பு: %s.".formatted(some.stream()
						.map(one -> tamil(one) + " " + count(one.getStock()))
						.collect(Collectors.joining(", "))));
			if (products.size() > some.size()) {
				words.say("The Products page has the rest.", "மற்றவை பொருட்கள் பக்கத்தில் உள்ளன.");
			}
			return words;
		}
		if (product.getStock().signum() < 0) {
			return words.say("More %s were sold than you recorded making. Please count your stock.".formatted(product.getName()),
					"%s: செய்ததாகப் பதிவு செய்ததைவிட அதிகம் விற்றிருக்கிறது. கையிருப்பை எண்ணிப் பாருங்கள்.".formatted(tamil(product)));
		}
		words.say("%s: %s left.".formatted(product.getName(), count(product.getStock())),
				"%s: %s இருக்கிறது.".formatted(tamil(product), count(product.getStock())));
		return product.isLow() ? words.say("It is running low.", "கையிருப்பு குறைகிறது.") : words;
	}

	private static Words lowStock(List<Product> products) {
		Words words = new Words().go("products");
		if (products.isEmpty()) {
			return noProducts(words);
		}
		List<Product> low = products.stream()
			.filter(Product::isLow)
			.sorted(Comparator.comparing(Product::getStock))
			.toList();
		if (low.isEmpty()) {
			return words.say("Nothing is running low.", "எந்தப் பொருளும் குறையவில்லை.");
		}
		return words.say("Running low: %s.".formatted(low.stream()
			.limit(6)
			.map(one -> "%s (%s left)".formatted(one.getName(),
					one.getStock().signum() <= 0 ? "none" : count(one.getStock())))
			.collect(Collectors.joining(", "))),
				"குறைந்து வருபவை: %s.".formatted(low.stream()
					.limit(6)
					.map(one -> one.getStock().signum() <= 0 ? tamil(one) + " (எதுவும் இல்லை)"
							: "%s (%s இருக்கிறது)".formatted(tamil(one), count(one.getStock())))
					.collect(Collectors.joining(", "))));
	}

	private Words price(Long ownerId, Product product, List<Product> products) {
		Words words = new Words().go("products");
		if (products.isEmpty()) {
			return noProducts(words);
		}
		Map<Long, PriceAdvice> advice = pricing.advice(ownerId)
			.stream()
			.collect(Collectors.toMap(PriceAdvice::productId, Function.identity()));
		if (product != null) {
			words.say("%s sells for %s.".formatted(product.getName(), rupees(product.getPrice())),
					"%s விலை %s.".formatted(tamil(product), rupees(product.getPrice())));
			return advise(product, advice.get(product.getId()), words, false);
		}
		List<Product> poor = products.stream()
			.filter(one -> !List.of(Level.GOOD, Level.NO_COST).contains(advice.get(one.getId()).level()))
			.toList();
		if (poor.isEmpty()) {
			words.say("The prices I can check earn you enough.", "நான் பார்க்க முடிந்த விலைகள் எல்லாம் போதுமான லாபம் தருகின்றன.");
		}
		else {
			poor.stream().limit(2).forEach(one -> advise(one, advice.get(one.getId()), words, true));
			if (poor.size() > 2) {
				words.say("%d more need a look on the Products page.".formatted(poor.size() - 2),
						"இன்னும் %d பொருட்களின் விலையைப் பொருட்கள் பக்கத்தில் பாருங்கள்.".formatted(poor.size() - 2));
			}
		}
		List<Product> noCost = products.stream()
			.filter(one -> advice.get(one.getId()).level() == Level.NO_COST)
			.toList();
		if (!noCost.isEmpty()) {
			words.say("Add what these cost you to make, so I can check them: %s.".formatted(names(noCost, Product::getName)),
					"இவற்றைச் செய்ய ஆகும் செலவைச் சேர்த்தால் பார்க்க முடியும்: %s.".formatted(names(noCost, Answers::tamil)));
		}
		return words;
	}

	/** The same advice as on the Products page. */
	private static Words advise(Product product, PriceAdvice advice, Words words, boolean named) {
		String en = named ? product.getName() + ": " : "";
		String ta = named ? tamil(product) + ": " : "";
		if (advice.level() == Level.NO_COST) {
			return words.say(en + "Add what it costs you to make, to get pricing advice.",
					ta + "விலை ஆலோசனை பெற, இதைச் செய்ய ஆகும் செலவைச் சேர்க்கவும்.");
		}
		String aim = rupees(advice.aim());
		String profit = rupees(advice.profitAtAim());
		return switch (advice.level()) {
			case LOSS -> advice.loss().signum() == 0
					? words.say("%sYou earn nothing on this. A price of %s would earn you %s on each.".formatted(en, aim, profit),
							"%sஇதில் லாபம் எதுவும் இல்லை. விலை %s என்றால் ஒவ்வொன்றிலும் %s லாபம் கிடைக்கும்.".formatted(ta, aim, profit))
					: words.say("%sYou lose %s on each one. A price of %s would earn you %s on each.".formatted(en,
							rupees(advice.loss()), aim, profit),
							"%sஒவ்வொன்றிலும் %s நஷ்டம். விலை %s என்றால் ஒவ்வொன்றிலும் %s லாபம் கிடைக்கும்.".formatted(ta,
									rupees(advice.loss()), aim, profit));
			case THIN -> words.say("%sYou keep only %s of every ₹100. A price of %s would earn you %s on each.".formatted(en,
					rupees(advice.keeps()), aim, profit),
					"%s₹100-க்கு விற்றால் %s மட்டுமே மிஞ்சுகிறது. விலை %s என்றால் ஒவ்வொன்றிலும் %s லாபம் கிடைக்கும்.".formatted(ta,
							rupees(advice.keeps()), aim, profit));
			case SOLD_LOW -> words.say(
					"%sLately you sold it for about %s each, below your price. Try not to go below %s.".formatted(en,
							rupees(advice.soldFor()), aim),
					"%sசமீபத்தில் ஒன்றை சுமார் %s-க்கு விற்றிருக்கிறீர்கள். இது உங்கள் விலையைவிடக் குறைவு. %s-க்குக் கீழே போக வேண்டாம்."
						.formatted(ta, rupees(advice.soldFor()), aim));
			case GOOD, NO_COST -> advice.aim().compareTo(product.getPrice()) < 0
					? words.say("%sIt is a good price. If someone bargains, try not to go below %s.".formatted(en, aim),
							"%sநல்ல விலை. பேரம் பேசினால் %s-க்குக் கீழே போக வேண்டாம்.".formatted(ta, aim))
					: words.say(en + "It is a good price.", ta + "நல்ல விலை.");
		};
	}

	/** Things that sell and will run out soon, the most profitable first. */
	private static Words makeMore(List<Product> products, Totals lately) {
		Words words = new Words().go("products");
		if (products.isEmpty()) {
			return noProducts(words);
		}
		if (lately.sold().isEmpty()) {
			return words.say("No sales were recorded in the last %d days, so I can't tell yet.".formatted(LATELY),
					"கடந்த %d நாட்களில் விற்பனை எதுவும் பதிவாகவில்லை. அதனால் இப்போது சொல்ல முடியவில்லை.".formatted(LATELY));
		}
		Map<Long, Product> byId = products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
		List<Item> soon = lately.sold()
			.stream()
			.filter(item -> item.productId() != null && byId.containsKey(item.productId()))
			.filter(item -> item.profit().signum() > 0)
			.filter(item -> byId.get(item.productId())
				.getStock()
				.multiply(BigDecimal.valueOf(LATELY))
				.compareTo(item.quantity().multiply(BigDecimal.valueOf(ENOUGH_FOR))) < 0)
			.sorted(Comparator.comparing(Item::profit).reversed())
			.limit(2)
			.toList();
		if (soon.isEmpty()) {
			return words.say("You have enough of what sells for about two weeks.",
					"விற்பனையாகும் பொருட்கள் சுமார் இரண்டு வாரத்துக்குப் போதுமான அளவு இருக்கின்றன.");
		}
		words.say("Make more of what sells and will run out soon.", "நன்றாக விற்று, சீக்கிரம் தீரப் போவதை இன்னும் செய்யுங்கள்.");
		for (Item item : soon) {
			Product product = byId.get(item.productId());
			boolean none = product.getStock().signum() <= 0;
			String left = count(product.getStock());
			words.say("%s: %s sold in the last %d days, %s left.".formatted(product.getName(), count(item.quantity()), LATELY,
					none ? "none" : left),
					"%s: கடந்த %d நாட்களில் %s விற்றது, %s.".formatted(tamil(product), LATELY, count(item.quantity()),
							none ? "இப்போது எதுவும் இல்லை" : "இப்போது %s இருக்கிறது".formatted(left)));
		}
		return words;
	}

	private static Words noProducts(Words words) {
		return words.say("You haven't added any products yet.", "இன்னும் பொருட்கள் எதுவும் சேர்க்கவில்லை.");
	}

	private static String names(List<Product> products, Function<Product, String> name) {
		String some = products.stream().limit(4).map(name).filter(Objects::nonNull).collect(Collectors.joining(", "));
		return products.size() > 4 ? some + "…" : some;
	}

	private static String tamil(Product product) {
		return product.getTamilName() == null || product.getTamilName().isBlank() ? product.getName()
				: product.getTamilName();
	}

	private static String tamil(String name, List<Product> products) {
		return WeekInWords.tamilName(name, products);
	}

	private static String count(BigDecimal quantity) {
		return quantity.stripTrailingZeros().toPlainString();
	}

}
