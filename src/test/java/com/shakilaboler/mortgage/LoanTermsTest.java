package com.shakilaboler.mortgage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LoanTermsTest {

    @Test
    void validTermsAreAccepted() {
        LoanTerms terms = LoanTerms.of("200000", "6.5", 30);
        assertEquals(360, terms.numberOfPayments());
    }

    @Test
    void boundariesAreAccepted() {
        assertDoesNotThrow(() -> LoanTerms.of("0.01", "0", 1));
        assertDoesNotThrow(() -> LoanTerms.of("1000000000", "30", 50));
    }

    @ParameterizedTest(name = "{0}, {1}%, {2} years -> {3}")
    @CsvSource(delimiter = '|', value = {
            "0          | 6.5  | 30 | Principal must be greater than 0.",
            "-5         | 6.5  | 30 | Principal must be greater than 0.",
            "1000000001 | 6.5  | 30 | Principal must be at most 1,000,000,000.",
            "100.555    | 6.5  | 30 | Principal can have at most 2 decimal places.",
            "200000     | -1   | 30 | Interest rate must be between 0 and 30 percent.",
            "200000     | 30.1 | 30 | Interest rate must be between 0 and 30 percent.",
            "200000     | 6.5  | 0  | Period must be between 1 and 50 years.",
            "200000     | 6.5  | 51 | Period must be between 1 and 50 years.",
    })
    void invalidTermsAreRejectedWithClearMessage(String principal, String rate, int years, String message) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> LoanTerms.of(principal, rate, years));
        assertEquals(message, e.getMessage());
    }

    @Test
    void nullsAreRejected() {
        assertThrows(NullPointerException.class, () -> new LoanTerms(null, BigDecimal.ONE, 30));
        assertThrows(NullPointerException.class, () -> new LoanTerms(BigDecimal.ONE, null, 30));
    }
}
