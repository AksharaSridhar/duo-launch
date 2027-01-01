package com.duolaunch.entry;

import com.duolaunch.account.SignedInOwner;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entries")
public class EntryController {

	private final EntryService service;

	EntryController(EntryService service) {
		this.service = service;
	}

	public record Message(@NotBlank @Size(max = 1000) String text) {
	}

	public record Line(@NotNull EntryType type, Long productId, @Size(max = 200) String itemName,
			@Positive @Digits(integer = 8, fraction = 3) BigDecimal quantity, @Size(max = 20) String unit,
			@PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal amount, @Size(max = 100) String customer,
			@PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal owed, LocalDate entryDate,
			Boolean restocked) {
	}

	public record Confirmation(@Size(max = 1000) String originalText,
			@NotEmpty @Size(max = 50) List<@Valid @NotNull Line> lines) {
	}

	/** Shows what the app understood. Saves nothing. */
	@PostMapping("/understand")
	List<DraftEntry> understand(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody Message message) {
		return service.understand(owner.id(), message.text());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	List<LedgerEntry> confirm(@AuthenticationPrincipal SignedInOwner owner,
			@Valid @RequestBody Confirmation confirmation) {
		return service.confirm(owner.id(), confirmation.originalText(), confirmation.lines());
	}

	/** Which records she wants to see. Anything left out matches every record. */
	public record Filter(EntryType type, Long productId, @Size(max = 100) String customer, LocalDate from,
			LocalDate to) {
	}

	/** Her latest records, newest first. Asking for more brings older ones. */
	@GetMapping
	List<LedgerEntry> recent(@AuthenticationPrincipal SignedInOwner owner,
			@RequestParam(defaultValue = "20") @Min(1) @Max(10000) int limit, @Valid Filter filter) {
		return service.recent(owner.id(), filter, limit);
	}

	/** Every customer named in her records, to choose one from. */
	@GetMapping("/customers")
	List<String> customers(@AuthenticationPrincipal SignedInOwner owner) {
		return service.customers(owner.id());
	}

	/** Corrects a saved record. Stock, totals and balances follow. */
	@PutMapping("/{id}")
	LedgerEntry correct(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id,
			@Valid @RequestBody Line line) {
		return service.correct(owner.id(), id, line);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id) {
		service.delete(owner.id(), id);
	}

	/** Customers who still owe her money, most first. */
	@GetMapping("/owed")
	List<EntryService.Owed> owed(@AuthenticationPrincipal SignedInOwner owner) {
		return service.owed(owner.id());
	}

	/** The last seven days, today included, with the seven before them to compare. */
	@GetMapping("/week")
	EntryService.Week week(@AuthenticationPrincipal SignedInOwner owner) {
		return service.week(owner.id());
	}

	/** Her business month by month, to show a bank or loan scheme. */
	@GetMapping("/summary")
	EntryService.Summary summary(@AuthenticationPrincipal SignedInOwner owner,
			@RequestParam(defaultValue = "3") @Min(1) @Max(12) int months) {
		return service.summary(owner.id(), months);
	}

	/** A bill for this sale, with anything else the same customer bought that day. */
	@GetMapping("/{id}/bill")
	EntryService.Bill bill(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id) {
		return service.bill(owner.id(), id);
	}

	/** A receipt for this payment, with the sales it was for. */
	@GetMapping("/{id}/receipt")
	EntryService.Receipt receipt(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id) {
		return service.receipt(owner.id(), id);
	}

	@GetMapping("/today")
	EntryService.Today today(@AuthenticationPrincipal SignedInOwner owner) {
		return service.today(owner.id());
	}

}
