package com.duolaunch.pricing;

import com.duolaunch.account.SignedInOwner;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Changes nothing: she saves a new price herself. */
@RestController
@RequestMapping("/api/pricing")
class PricingController {

	private final PricingService pricing;

	PricingController(PricingService pricing) {
		this.pricing = pricing;
	}

	@GetMapping
	List<PriceAdvice> advice(@AuthenticationPrincipal SignedInOwner owner) {
		return pricing.advice(owner.id());
	}

}
