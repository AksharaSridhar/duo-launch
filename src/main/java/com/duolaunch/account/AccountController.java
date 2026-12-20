package com.duolaunch.account;

import com.duolaunch.account.AccountService.LoginResult;
import com.duolaunch.account.AccountService.PinCheck;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/account")
public class AccountController {

	private static final String SIX_DIGITS = "[0-9]{6}";

	private final AccountService service;

	private final SecurityContextRepository sessions;

	AccountController(AccountService service, SecurityContextRepository sessions) {
		this.service = service;
		this.sessions = sessions;
	}

	record SignUp(@NotBlank @Size(max = 20) String mobile, @NotBlank @Size(max = 100) String name,
			@NotBlank @Size(max = 100) String businessName, @NotNull @Pattern(regexp = SIX_DIGITS) String pin) {
	}

	record Login(@NotBlank @Size(max = 20) String mobile, @NotNull @Pattern(regexp = SIX_DIGITS) String pin) {
	}

	record Profile(@NotBlank @Size(max = 100) String name, @NotBlank @Size(max = 100) String businessName) {
	}

	record PinChange(@NotNull @Pattern(regexp = SIX_DIGITS) String currentPin,
			@NotNull @Pattern(regexp = SIX_DIGITS) String newPin) {
	}

	/** Everything about an account that may leave the server. */
	record AccountView(String mobile, String name, String businessName) {

		static AccountView of(Account account) {
			return new AccountView(account.getMobile(), account.getName(), account.getBusinessName());
		}
	}

	@GetMapping
	AccountView me(@AuthenticationPrincipal SignedInOwner owner) {
		return AccountView.of(service.get(owner.id()));
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	AccountView signUp(@Valid @RequestBody SignUp form, HttpServletRequest request, HttpServletResponse response) {
		Account account = service.signUp(form.mobile(), form.name(), form.businessName(), form.pin());
		startSession(account, request, response);
		return AccountView.of(account);
	}

	@PostMapping("/login")
	AccountView logIn(@Valid @RequestBody Login form, HttpServletRequest request, HttpServletResponse response) {
		LoginResult result = service.logIn(form.mobile(), form.pin());
		requireRight(result.check(), HttpStatus.UNAUTHORIZED);
		startSession(result.account(), request, response);
		return AccountView.of(result.account());
	}

	@PutMapping
	AccountView rename(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody Profile form) {
		return AccountView.of(service.rename(owner.id(), form.name(), form.businessName()));
	}

	@PutMapping("/pin")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void changePin(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody PinChange form) {
		// Not 401: she is signed in, only this PIN is wrong.
		requireRight(service.changePin(owner.id(), form.currentPin(), form.newPin()),
				HttpStatus.UNPROCESSABLE_CONTENT);
	}

	private static void requireRight(PinCheck check, HttpStatus whenWrong) {
		if (check == PinCheck.LOCKED) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many wrong PINs. Try again later");
		}
		if (check == PinCheck.WRONG) {
			throw new ResponseStatusException(whenWrong, "Wrong mobile number or PIN");
		}
	}

	private void startSession(Account account, HttpServletRequest request, HttpServletResponse response) {
		// A fresh session, so nothing planted or left over from before login carries on.
		if (request.getSession(false) != null) {
			request.getSession(false).invalidate();
		}
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(UsernamePasswordAuthenticationToken
			.authenticated(new SignedInOwner(account.getId()), null, List.of()));
		SecurityContextHolder.setContext(context);
		sessions.saveContext(context, request, response);
	}

}
