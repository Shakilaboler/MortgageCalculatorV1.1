package com.shakilaboler.mortgage;

import java.math.BigDecimal;

/**
 * Turns user text into numbers. Every method throws
 * {@link IllegalArgumentException} with a message that can be shown to the user.
 */
public final class InputParser {

    private InputParser() {
    }

    /** Accepts "200000", "200,000", "$200,000.50". */
    public static BigDecimal parseMoney(String text) {
        String cleaned = clean(text, "Please enter an amount.").replace("$", "").replace(",", "");
        return parseDecimal(cleaned, "Please enter a valid amount, for example 200000 or 200,000.");
    }

    /** Accepts "6.5" or "6.5%". */
    public static BigDecimal parseRate(String text) {
        String cleaned = clean(text, "Please enter an interest rate.").replace("%", "").trim();
        return parseDecimal(cleaned, "Please enter a valid interest rate, for example 6.5.");
    }

    /** Accepts a whole number of years, for example "30". */
    public static int parseYears(String text) {
        String cleaned = clean(text, "Please enter a period in years.");
        try {
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a whole number of years, for example 30.");
        }
    }

    private static String clean(String text, String emptyMessage) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(emptyMessage);
        }
        return text.trim();
    }

    private static BigDecimal parseDecimal(String text, String message) {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(message);
        }
    }
}
