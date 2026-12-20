package com.duolaunch.entry;

import com.duolaunch.product.Product;
import java.util.List;

/** Turns what she said into draft entries. The GenAI version will implement this too. */
public interface EntryParser {

	List<DraftEntry> parse(String text, List<Product> products);

}
