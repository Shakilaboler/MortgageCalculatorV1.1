package com.shakilaboler.mortgage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MortgageCalculatorTest {

    @Test
    @DisplayName("$200,000 at 6.5% for 30 years is $1,264.14 a month")
    void knownExample() {
        assertEquals(new BigDecimal("1264.14"),
                MortgageCalculator.monthlyPayment(LoanTerms.of("200000", "6.5", 30)));
    }

    @ParameterizedTest(name = "{0} at {1}% for {2} years = {3}")
    @CsvSource({
            "100000,    5,     15, 790.79",
            "300000,    7,     30, 1995.91",
            "250000,    4.25,  30, 1229.85",
            "450000,    6.875, 30, 2956.18",
            "1000,      30,    1,  97.49",
            "200000.50, 6.5,   30, 1264.14",
    })
    void otherKnownPayments(String principal, String rate, int years, String expected) {
        assertEquals(new BigDecimal(expected),
                MortgageCalculator.monthlyPayment(LoanTerms.of(principal, rate, years)));
    }

    @Test
    void zeroRateSplitsPrincipalEvenly() {
        assertEquals(new BigDecimal("1000.00"),
                MortgageCalculator.monthlyPayment(LoanTerms.of("120000", "0", 10)));
    }

    @Test
    void zeroRateRoundsToTheCent() {
        assertEquals(new BigDecimal("277.78"),
                MortgageCalculator.monthlyPayment(LoanTerms.of("100000", "0", 30)));
    }

    @Test
    void paymentAlwaysHasTwoDecimalPlaces() {
        assertEquals(2, MortgageCalculator.monthlyPayment(LoanTerms.of("120000", "0", 10)).scale());
    }

    @Test
    void scheduleEndsAtExactlyZero() {
        List<Payment> rows = MortgageCalculator.schedule(LoanTerms.of("200000", "6.5", 30));
        assertEquals(360, rows.size());
        assertEquals(0, rows.get(rows.size() - 1).remainingBalance().signum());
    }

    @Test
    void schedulePrincipalAddsUpToTheLoan() {
        LoanTerms terms = LoanTerms.of("200000", "6.5", 30);
        BigDecimal repaid = MortgageCalculator.schedule(terms).stream()
                .map(Payment::principal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, repaid.compareTo(terms.principal()));
    }

    @Test
    void firstMonthSplitsInterestAndPrincipal() {
        Payment first = MortgageCalculator.schedule(LoanTerms.of("200000", "6.5", 30)).get(0);
        // 200,000 * 0.065 / 12 = 1,083.33 interest
        assertEquals(new BigDecimal("1083.33"), first.interest());
        assertEquals(new BigDecimal("180.81"), first.principal());
        assertEquals(new BigDecimal("199819.19"), first.remainingBalance());
    }

    @Test
    void everyRowAddsUp() {
        for (Payment row : MortgageCalculator.schedule(LoanTerms.of("350000", "5.75", 20))) {
            assertEquals(row.amount(), row.principal().add(row.interest()));
            assertTrue(row.remainingBalance().signum() >= 0);
        }
    }

    @Test
    void zeroRateScheduleAdjustsLastPayment() {
        List<Payment> rows = MortgageCalculator.schedule(LoanTerms.of("100000", "0", 30));
        assertEquals(360, rows.size());
        // 359 payments of 277.78 = 99,723.02, so the last one is 276.98
        assertEquals(new BigDecimal("276.98"), rows.get(359).amount());
        assertEquals(0, rows.get(359).remainingBalance().signum());
    }

    @Test
    void summaryTotalsMatchTheSchedule() {
        LoanSummary summary = MortgageCalculator.summarize(LoanTerms.of("200000", "6.5", 30));
        assertEquals(new BigDecimal("1264.14"), summary.monthlyPayment());
        assertEquals(summary.totalPaid(), summary.terms().principal().add(summary.totalInterest()));
        // About 1,264.14 * 360 = 455,090.40, within a few dollars after last-payment rounding
        BigDecimal approx = new BigDecimal("455090.40");
        assertTrue(summary.totalPaid().subtract(approx).abs().compareTo(new BigDecimal("5")) < 0,
                "total paid was " + summary.totalPaid());
    }
}
