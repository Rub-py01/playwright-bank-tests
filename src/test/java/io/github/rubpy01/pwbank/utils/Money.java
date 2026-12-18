package io.github.rubpy01.pwbank.utils;

import java.math.BigDecimal;

/** Turns UI amounts such as "$1,234.50" or "-$20.00" into BigDecimal. */
public final class Money {

    private Money() {
    }

    public static BigDecimal parse(String text) {
        String cleaned = text.replaceAll("[^0-9.\\-]", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("No numeric amount found in '" + text + "'");
        }
        return new BigDecimal(cleaned);
    }
}
