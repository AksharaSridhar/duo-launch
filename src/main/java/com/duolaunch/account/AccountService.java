package com.duolaunch.account;

import java.time.Instant;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

	private static final Pattern INDIAN_MOBILE = Pattern.compile("[6-9]\\d{9}");

	private final AccountRepository accounts;

	private final PasswordEncoder encoder;

	private final String unusedHash;

	AccountService(AccountRepository accounts, PasswordEncoder encoder) {
		this.accounts = accounts;
		this.encoder = encoder;
		this.unusedHash = encoder.encode("no account has this PIN");
	}

	enum PinCheck {

		RIGHT, WRONG, LOCKED

	}

	record LoginResult(PinCheck check, Account account) {
	}

	Account signUp(String mobile, String name, String businessName, String pin) {
		String number = cleanMobile(mobile);
		if (!INDIAN_MOBILE.matcher(number).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a 10-digit Indian mobile number");
		}
		requireStrongPin(pin);
		if (accounts.existsByMobile(number)) {
			throw mobileTaken();
		}
		try {
			return accounts.saveAndFlush(new Account(number, name.strip(), businessName.strip(), encoder.encode(pin)));
		}
		catch (DataIntegrityViolationException ex) {
			throw mobileTaken();
		}
	}

	/** Returns the outcome instead of throwing, so a wrong attempt is still counted. */
	@Transactional
	LoginResult logIn(String mobile, String pin) {
		Optional<Account> found = accounts.findByMobile(cleanMobile(mobile));
		if (found.isEmpty()) {
			encoder.matches(pin, unusedHash);
			return new LoginResult(PinCheck.WRONG, null);
		}
		return new LoginResult(checkPin(found.get().getId(), pin), found.get());
	}

	@Transactional
	PinCheck changePin(Long id, String currentPin, String newPin) {
		requireStrongPin(newPin);
		PinCheck check = checkPin(id, currentPin);
		if (check == PinCheck.RIGHT) {
			get(id).changePin(encoder.encode(newPin));
		}
		return check;
	}

	@Transactional
	Account rename(Long id, String name, String businessName) {
		Account account = get(id);
		account.rename(name.strip(), businessName.strip());
		return account;
	}

	Account get(Long id) {
		return accounts.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again"));
	}

	private PinCheck checkPin(Long id, String pin) {
		Account account = accounts.lockById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again"));
		Instant now = Instant.now();
		if (account.isLocked(now)) {
			return PinCheck.LOCKED;
		}
		if (encoder.matches(pin, account.getPinHash())) {
			account.pinWasRight();
			return PinCheck.RIGHT;
		}
		account.pinWasWrong(now);
		return account.isLocked(now) ? PinCheck.LOCKED : PinCheck.WRONG;
	}

	private static String cleanMobile(String mobile) {
		String digits = mobile.replaceAll("[\\s()+-]", "");
		if (digits.length() == 12 && digits.startsWith("91")) {
			return digits.substring(2);
		}
		return digits.length() == 11 && digits.startsWith("0") ? digits.substring(1) : digits;
	}

	/** Refuses the first guesses anyone would try, such as 111111 and 123456. */
	private static void requireStrongPin(String pin) {
		boolean repeated = pin.chars().distinct().count() == 1;
		if (repeated || "01234567890".contains(pin) || "09876543210".contains(pin)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a PIN that is harder to guess");
		}
	}

	private static ResponseStatusException mobileTaken() {
		return new ResponseStatusException(HttpStatus.CONFLICT, "This mobile number already has an account");
	}

}
