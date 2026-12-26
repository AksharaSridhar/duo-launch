package com.duolaunch.ask;

import com.duolaunch.product.Product;

/**
 * What she is asking.
 *
 * @param product the product she named, or null
 * @param customer the customer she named, as she said it, or null
 */
record Question(Topic topic, Period period, Product product, String customer) {
}
