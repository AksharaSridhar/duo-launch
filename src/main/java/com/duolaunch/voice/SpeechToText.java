package com.duolaunch.voice;

/** Turns a short voice note into text. Nothing is kept: the audio is forgotten once the text comes back. */
public interface SpeechToText {

	/** False when no key is set, so the page can hide the microphone. */
	boolean ready();

	/** @throws SpeechException if the words could not be written down */
	String transcribe(byte[] audio, String contentType);

}
