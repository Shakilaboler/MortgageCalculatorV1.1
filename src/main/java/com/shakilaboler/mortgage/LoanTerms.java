package com.shakilaboler.mortgage;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * The inputs for a fixed-rate mortgage.
 *
 * <p>All rules are checked when the record is built, so a {@code LoanTerms}
 * object is always valid.
 *
 * @param principal          amount borrowed, in dollars (greater than 0, at most 2 decimal places)
 * @param annualRatePercent  yearly interest rate as a percent, for example 6.5 (0 to 30)
 * @param years              length of the loan in years (1 to 50)
 */
public record LoanTerms(BigDecimal principal, BigDecimal annualRatePercent, int years) {

    public static final BigDecimal MAX_PRINCIPAL = new BigDecimal("1000000000");
    public static final BigDecimal MAX_RATE_PERCENT = new BigDecimal("30");
    public static final int MIN_YEARS = 1;
    public static final int MAX_YEARS = 50;
    public static final int MONTHS_PER_YEAR = 12;

    public LoanTerms {
        validatePrincipal(principal);
        validateRate(annualRatePercent);
        validateYears(years);
    }

    /** Checks a principal on its own, so a prompt can reject it right away. */
    public static BigDecimal validatePrincipal(BigDecimal principal) {
        Objects.requireNonNull(principal, "Principal is required.");
        if (principal.signum() <= 0) {
            throw new IllegalArgumentException("Principal must be greater than 0.");
        }
        if (principal.compareTo(MAX_PRINCIPAL) > 0) {
            throw new IllegalArgumentException("Principal must be at most 1,000,000,000.");
        }
        if (principal.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Principal can have at most 2 decimal places.");
        }
        return principal;
    }

    /** Checks an annual rate on its own. */
    public static BigDecimal validateRate(BigDecimal annualRatePercent) {
        Objects.requireNonNull(annualRatePercent, "Interest rate is required.");
        if (annualRatePercent.signum() < 0 || annualRatePercent.compareTo(MAX_RATE_PERCENT) > 0) {
            throw new IllegalArgumentException("Interest rate must be between 0 and 30 percent.");
        }
        return annualRatePercent;
    }

    /** Checks a loan length on its own. */
    public static int validateYears(int years) {
        if (years < MIN_YEARS || years > MAX_YEARS) {
            throw new IllegalArgumentException("Period must be between 1 and 50 years.");
        }
        return years;
    }

    /** Convenience factory for code and tests. */
    public static LoanTerms of(String principal, String annualRatePercent, int years) {
        return new LoanTerms(new BigDecimal(principal), new BigDecimal(annualRatePercent), years);
    }

    /** Total number of monthly payments. */
    public int numberOfPayments() {
        return years * MONTHS_PER_YEAR;
    }
}
