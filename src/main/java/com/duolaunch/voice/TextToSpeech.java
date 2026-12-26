package com.duolaunch.voice;

/** Reads text aloud. Neither the text nor the audio is kept. */
public interface TextToSpeech {

	/**
	 * @param language "ta" or "en"
	 * @return MP3 audio
	 * @throws SpeechException if it could not be read aloud
	 */
	byte[] speak(String text, String language);

}
