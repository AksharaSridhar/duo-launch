package com.duolaunch.scheme;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Matches her answers to government schemes. The answers are used once and never saved or logged. */
@RestController
@RequestMapping("/api/schemes")
class SchemeController {

	record Form(@NotNull @Min(18) @Max(100) Integer age, @NotNull Boolean livesInTamilNadu, @NotNull Boolean running,
			@NotNull SchemeMatcher.Work work, @NotNull Boolean fiveYears, @NotNull Boolean hadSubsidy,
			@NotNull SchemeMatcher.Need need) {
	}

	@PostMapping
	List<SchemeMatcher.Match> match(@Valid @RequestBody Form form) {
		return SchemeMatcher.match(new SchemeMatcher.Answers(form.age(), form.livesInTamilNadu(), form.running(),
				form.work(), form.fiveYears(), form.hadSubsidy(), form.need()));
	}

}
