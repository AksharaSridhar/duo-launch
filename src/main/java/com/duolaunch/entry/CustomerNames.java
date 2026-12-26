package com.duolaunch.entry;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Knows which names are the same customer. Capitals and spaces never matter, and a name in Tamil letters is the same
 * customer as one in English letters that sounds like it: "தேவி" and "Devi". Two spellings in the same letters, such
 * as "Latha" and "Lata", stay two customers, because they may well be two people.
 * <p>
 * Names must be given in the order they were recorded. A name joins a customer already known, and a later name never
 * changes that, so old balances stay as they were.
 */
final class CustomerNames {

	private static final Map<Character, String> CONSONANTS = Map.ofEntries(Map.entry('க', "k"), Map.entry('ங', "n"),
			Map.entry('ச', "s"), Map.entry('ஞ', "n"), Map.entry('ட', "t"), Map.entry('ண', "n"), Map.entry('த', "t"),
			Map.entry('ந', "n"), Map.entry('ப', "p"), Map.entry('ம', "m"), Map.entry('ய', "y"), Map.entry('ர', "r"),
			Map.entry('ல', "l"), Map.entry('வ', "v"), Map.entry('ழ', "l"), Map.entry('ள', "l"), Map.entry('ற', "r"),
			Map.entry('ன', "n"), Map.entry('ஜ', "j"), Map.entry('ஷ', "s"), Map.entry('ஸ', "s"), Map.entry('ஹ', "k"),
			Map.entry('ஶ', "s"));

	/** Vowels on their own, and the signs that follow a consonant. */
	private static final Map<Character, String> VOWELS = Map.ofEntries(Map.entry('அ', "a"), Map.entry('ஆ', "a"),
			Map.entry('இ', "i"), Map.entry('ஈ', "i"), Map.entry('உ', "u"), Map.entry('ஊ', "u"), Map.entry('எ', "e"),
			Map.entry('ஏ', "e"), Map.entry('ஐ', "ai"), Map.entry('ஒ', "o"), Map.entry('ஓ', "o"), Map.entry('ஔ', "au"),
			Map.entry('\u0BBE', "a"), Map.entry('\u0BBF', "i"), Map.entry('\u0BC0', "i"), Map.entry('\u0BC1', "u"),
			Map.entry('\u0BC2', "u"), Map.entry('\u0BC6', "e"), Map.entry('\u0BC7', "e"), Map.entry('\u0BC8', "ai"),
			Map.entry('\u0BCA', "o"), Map.entry('\u0BCB', "o"), Map.entry('\u0BCC', "au"));

	/** Marks a consonant with no vowel after it. */
	private static final char PULLI = '\u0BCD';

	private static final class Customer {

		private final String key;

		private final String sound;

		private boolean inTamil;

		private boolean inEnglish;

		private Customer(String key, String sound) {
			this.key = key;
			this.sound = sound;
		}

		private boolean isWrittenIn(boolean tamil) {
			return tamil ? inTamil : inEnglish;
		}

	}

	private final Map<String, Customer> byName = new HashMap<>();

	private final List<Customer> customers = new ArrayList<>();

	/** The same text for every name of the same customer. */
	String key(String name) {
		return byName.computeIfAbsent(clean(name), this::find).key;
	}

	private Customer find(String name) {
		boolean tamil = isTamil(name);
		String sound = sound(name);
		List<Customer> alike = customers.stream()
			.filter(customer -> customer.sound.equals(sound) && !customer.isWrittenIn(tamil))
			.toList();
		Customer customer;
		// With two to choose from there is no telling which, so it stays apart.
		if (alike.size() == 1 && !sound.isBlank()) {
			customer = alike.getFirst();
		}
		else {
			customer = new Customer(name, sound);
			customers.add(customer);
		}
		if (tamil) {
			customer.inTamil = true;
		}
		else {
			customer.inEnglish = true;
		}
		return customer;
	}

	private static String clean(String name) {
		return Normalizer.normalize(name, Normalizer.Form.NFC)
			.replaceAll("[\\u200B-\\u200D]", "")
			.strip()
			.replaceAll("\\s+", " ")
			.toLowerCase(Locale.ROOT);
	}

	private static boolean isTamil(String name) {
		return name.chars().anyMatch(letter -> letter >= 0x0B80 && letter <= 0x0BFF);
	}

	/**
	 * Writes a name the way it sounds, the same from either alphabet. Tamil has one letter for k and g, for t, d and
	 * th, and for p and b, so those can't be told apart. Different vowels can: Sudha is not Seetha.
	 */
	static String sound(String name) {
		String cleaned = clean(name);
		String sound = isTamil(cleaned) ? fromTamil(cleaned) : fromEnglish(cleaned);
		return sound.replaceAll("[^a-z ]", "")
			.replaceAll("(.)\\1+", "$1")
			// Tamil adds a vowel English leaves out: பிரியா is Priya, காவியா is Kavya, லட்சுமி is Lakshmi.
			.replaceAll("([ktp])[iu]r", "$1r")
			.replaceAll("([^aeiou ])iy", "$1y")
			.replace("ksum", "ksm")
			.strip();
	}

	private static String fromTamil(String name) {
		String letters = name.replace("ற்ற", "ட்ர").replace("ஞ்ச", "ஞ்ஜ").replace("ட்ச", "க்ஸ");
		StringBuilder sound = new StringBuilder();
		for (int i = 0; i < letters.length(); i++) {
			char letter = letters.charAt(i);
			String consonant = CONSONANTS.get(letter);
			if (consonant == null) {
				sound.append(VOWELS.getOrDefault(letter, letter < 128 ? String.valueOf(letter) : ""));
				continue;
			}
			sound.append(consonant);
			char next = i + 1 < letters.length() ? letters.charAt(i + 1) : ' ';
			// A consonant with nothing on it is said with an "a".
			if (next != PULLI && !(next >= '\u0BBE' && next <= '\u0BCC')) {
				sound.append('a');
			}
		}
		return sound.toString();
	}

	private static String fromEnglish(String name) {
		return Normalizer.normalize(name, Normalizer.Form.NFD)
			.replaceAll("\\p{M}", "")
			.replace("x", "ks")
			.replaceAll("\\bgn", "n")
			.replaceAll("sh|ch", "s")
			.replace("zh", "l")
			.replaceAll("ph|bh|[bf]", "p")
			.replaceAll("th|dh|d", "t")
			.replaceAll("kh|gh|[gqc]", "k")
			.replace('w', 'v')
			.replace('z', 'j')
			.replaceAll("e{2,}", "i")
			.replaceAll("o{2,}", "u")
			// Silent at the end or before another consonant, as in Sarah.
			.replaceAll("h(?![aeiou])", "")
			.replace('h', 'k');
	}

}
