package com.duolaunch.voice;

public class SpeechException extends RuntimeException {

	public enum Reason {

		/** No key, a wrong key or no credit left. She can still type. */
		UNAVAILABLE,

		/** Silence, noise, a damaged file or more than 30 seconds. Trying again may help. */
		UNCLEAR,

		/** The service failed or did not answer. */
		FAILED

	}

	private final Reason reason;

	public SpeechException(Reason reason, String message) {
		super(message);
		this.reason = reason;
	}

	public Reason reason() {
		return reason;
	}

}
