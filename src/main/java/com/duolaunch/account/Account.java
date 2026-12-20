package com.duolaunch.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Duration;
import java.time.Instant;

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

	public Long getId() {
		return id;
	}

	String getMobile() {
		return mobile;
	}

	String getName() {
		return name;
	}

	String getBusinessName() {
		return businessName;
	}

	String getPinHash() {
		return pinHash;
	}

}
