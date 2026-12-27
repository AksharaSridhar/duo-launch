package com.duolaunch.ask;

import java.util.Map;
import java.util.Optional;

/** A generative AI model. It never sees her records, and never works out a number. */
public interface LanguageModel {

	/**
	 * @param shape a JSON Schema the reply must follow, or null for plain text
	 * @return the reply, or empty when there is no key, no credit or no answer
	 */
	Optional<String> reply(String instructions, String message, Map<String, Object> shape);

}
