package com.duolaunch.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Duration;
import java.time.Instant;
import org.hibernate.annotations.ColumnDefault;

@Entity
public class Account {

	private static final int ATTEMPTS_ALLOWED = 5;

	private static final Duration LOCK_TIME = Duration.ofMinutes(15);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Ten digits, without +91. */
	@Column(nullable = false, unique = true, length = 10)
	private String mobile;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String businessName;

	@Column(nullable = false)
	private String pinHash;

	@Column(nullable = false)
	private int wrongPins;

	private Instant lockedUntil;

	/** Lets her choose a new PIN if she forgets it. Hashed like the PIN. Empty until she has one. */
	private String recoveryHash;

	/** Counted apart from PINs, so she can still use her code after locking herself out with wrong ones. */
	@Column(nullable = false)
	@ColumnDefault("0")
	private int wrongCodes;

	private Instant codeLockedUntil;

	@Column(nullable = false)
	private Instant createdAt;

	protected Account() {
	}

	public Account(String mobile, String name, String businessName, String pinHash) {
		this.mobile = mobile;
		this.pinHash = pinHash;
		this.createdAt = Instant.now();
		rename(name, businessName);
	}

	void rename(String name, String businessName) {
		this.name = name;
		this.businessName = businessName;
	}

	void changePin(String pinHash) {
		this.pinHash = pinHash;
	}

	boolean isLocked(Instant now) {
		return lockedUntil != null && now.isBefore(lockedUntil);
	}

	void pinWasRight() {
		wrongPins = 0;
		lockedUntil = null;
	}

	void pinWasWrong(Instant now) {
		wrongPins++;
		if (wrongPins >= ATTEMPTS_ALLOWED) {
			wrongPins = 0;
			lockedUntil = now.plus(LOCK_TIME);
		}
	}

	void useRecoveryCode(String recoveryHash) {
		this.recoveryHash = recoveryHash;
		wrongCodes = 0;
		codeLockedUntil = null;
	}

	boolean isCodeLocked(Instant now) {
		return codeLockedUntil != null && now.isBefore(codeLockedUntil);
	}

	void codeWasWrong(Instant now) {
		wrongCodes++;
		if (wrongCodes >= ATTEMPTS_ALLOWED) {
			wrongCodes = 0;
			codeLockedUntil = now.plus(LOCK_TIME);
		}
	}

	String getRecoveryHash() {
		return recoveryHash;
	}

	public Long getId() {
		return id;
	}

	String getMobile() {
		return mobile;
	}

	String getName() {
		return name;
	}

	public String getBusinessName() {
		return businessName;
	}

	String getPinHash() {
		return pinHash;
	}

}
