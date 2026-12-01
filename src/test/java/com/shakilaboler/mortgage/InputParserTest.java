package com.shakilaboler.mortgage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class InputParserTest {

    @ParameterizedTest
    @ValueSource(strings = {"200000", "200,000", "$200,000", " 200000 ", "200000.00"})
    void moneyFormatsAreAccepted(String text) {
        assertEquals(0, new BigDecimal("200000").compareTo(InputParser.parseMoney(text)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "12a", "1.2.3", "$"})
    void badMoneyIsRejected(String text) {
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseMoney(text));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankInputIsRejected(String text) {
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseMoney(text));
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseRate(text));
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseYears(text));
    }

    @Test
    void rateAcceptsPercentSign() {
        assertEquals(new BigDecimal("6.5"), InputParser.parseRate("6.5%"));
        assertEquals(new BigDecimal("6.5"), InputParser.parseRate("6.5"));
    }

    @Test
    void badRateIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> InputParser.parseRate("six"));
        assertEquals("Please enter a valid interest rate, for example 6.5.", e.getMessage());
    }

    @Test
    void yearsMustBeWhole() {
        assertEquals(30, InputParser.parseYears("30"));
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseYears("30.5"));
        // The old version stored years in a byte, so 200 failed with a confusing message.
        assertEquals(200, InputParser.parseYears("200"));
    }
}
