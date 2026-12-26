package com.duolaunch.ask;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.account.SignedInOwner;
import com.duolaunch.entry.EntryService;
import com.duolaunch.entry.EntryService.Owed;
import com.duolaunch.pricing.PriceAdvice;
import com.duolaunch.product.Product;
import com.duolaunch.product.ProductRepository;
import com.duolaunch.voice.SpeechException;
import com.duolaunch.voice.TextToSpeech;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Answers her questions about her business, and drafts messages to her customers. Saves nothing, neither records nor
 * what she asked.
 */
@RestController
@RequestMapping("/api/ask")
class AskController {

	private final ModelQuestions model;

	private final Answers answers;

	private final OfferWriter offers;

	private final TextToSpeech reader;

	private final EntryService entries;

	private final ProductRepository products;

	private final AccountRepository accounts;

	AskController(ModelQuestions model, Answers answers, OfferWriter offers, TextToSpeech reader, EntryService entries,
			ProductRepository products, AccountRepository accounts) {
		this.model = model;
		this.answers = answers;
		this.offers = offers;
		this.reader = reader;
		this.entries = entries;
		this.products = products;
		this.accounts = accounts;
	}

	record Asked(@NotBlank @Size(max = 300) String text) {
	}

	/** An answer to hear, by what it was about. The words are worked out again, never taken from the page. */
	record Aloud(@NotNull Topic topic, @NotNull Period period, Long productId, @Size(max = 300) String customer,
			@NotNull @Pattern(regexp = "ta|en") String language) {
	}

	record Offer(Long productId, Occasion occasion, @Positive @Digits(integer = 8, fraction = 2) BigDecimal offerPrice,
			@NotNull @Pattern(regexp = "ta|en") String language) {
	}

	/** @param price whether the price in the message still earns her enough, or null for only a greeting */
	record Written(String text, boolean ai, PriceAdvice price) {
	}

	@PostMapping
	Answer ask(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody Asked asked) {
		String text = asked.text().strip();
		List<Product> hers = products.findByOwnerIdOrderByName(owner.id());
		QuestionRules.Guess guess = QuestionRules.read(text, hers);
		Question question = guess == null ? null : withCustomer(owner.id(), guess.question(), text);
		// Naming a customer she has settles who a question about money owed is about.
		boolean sure = guess != null && (guess.sure() || question.customer() != null);
		boolean ai = false;
		if (!sure) {
			Optional<Question> read = model.read(text, hers);
			if (read.isPresent()) {
				question = withCustomer(owner.id(), read.get(), text);
				ai = true;
			}
		}
		if (question == null) {
			return Answers.notMine().to(new Question(Topic.OTHER, Period.NONE, null, null), null, false);
		}
		Occasion occasion = question.topic() == Topic.MESSAGE ? Occasion.in(text) : null;
		return answers.answer(owner.id(), question, hers).to(question, occasion, ai);
	}

	private Question withCustomer(Long ownerId, Question question, String text) {
		if (question.topic() != Topic.OWED) {
			return question;
		}
		return entries.customerIn(ownerId, text)
			.map(Owed::customer)
			.map(name -> new Question(question.topic(), question.period(), question.product(), name))
			.orElse(question);
	}

	@PostMapping("/aloud")
	ResponseEntity<byte[]> aloud(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody Aloud asked) {
		Product product = asked.productId() == null ? null : find(owner, asked.productId());
		Question question = new Question(asked.topic(), asked.period(), product, asked.customer());
		Answer answer = answers.answer(owner.id(), question, products.findByOwnerIdOrderByName(owner.id()))
			.to(question, null, false);
		return ResponseEntity.ok()
			.contentType(MediaType.valueOf("audio/mpeg"))
			.body(reader.speak(asked.language().equals("ta") ? answer.taAloud() : answer.enAloud(), asked.language()));
	}

	@PostMapping("/message")
	Written message(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody Offer offer) {
		Product product = offer.productId() == null ? null : find(owner, offer.productId());
		if (product == null && (offer.occasion() == null || offer.offerPrice() != null)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a product or an occasion");
		}
		if (offer.offerPrice() != null && offer.offerPrice().compareTo(product.getPrice()) >= 0) {
			throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "An offer is lower than the usual price");
		}
		String businessName = accounts.findById(owner.id()).orElseThrow().getBusinessName();
		OfferWriter.Draft draft = offers.write(product, offer.occasion(), offer.offerPrice(), businessName,
				offer.language().equals("ta"));
		PriceAdvice price = product == null ? null : PriceAdvice.of(product.getId(),
				offer.offerPrice() == null ? product.getPrice() : offer.offerPrice(), product.getCost(), null);
		return new Written(draft.text(), draft.ai(), price);
	}

	private Product find(SignedInOwner owner, Long productId) {
		return products.findByIdAndOwnerId(productId, owner.id())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	@ExceptionHandler
	ProblemDetail voiceFailed(SpeechException error) {
		return ProblemDetail.forStatus(error.reason() == SpeechException.Reason.UNAVAILABLE
				? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY);
	}

}
