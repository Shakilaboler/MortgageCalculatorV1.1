package com.shakilaboler.mortgage;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Fixed-rate mortgage math.
 *
 * <p>Monthly payment: {@code M = P * r / (1 - (1 + r)^-n)}, where {@code P} is the
 * principal, {@code r} is the monthly rate and {@code n} is the number of payments.
 * When the rate is 0 the payment is simply {@code P / n}.
 *
 * <p>All money math uses {@link BigDecimal}. Payments are rounded to the cent
 * (half up), the way lenders quote them.
 */
public final class MortgageCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal MONTHS = BigDecimal.valueOf(LoanTerms.MONTHS_PER_YEAR);
    private static final int CENTS = 2;

    private MortgageCalculator() {
    }

    /** The monthly rate as a fraction, for example 6.5% a year becomes 0.0054166... */
    static BigDecimal monthlyRate(LoanTerms terms) {
        return terms.annualRatePercent().divide(HUNDRED, MC).divide(MONTHS, MC);
    }

    /** The monthly payment, rounded to the cent. */
    public static BigDecimal monthlyPayment(LoanTerms terms) {
        return exactMonthlyPayment(terms).setScale(CENTS, RoundingMode.HALF_UP);
    }

    private static BigDecimal exactMonthlyPayment(LoanTerms terms) {
        BigDecimal principal = terms.principal();
        int n = terms.numberOfPayments();
        BigDecimal r = monthlyRate(terms);

        if (r.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(n), MC);
        }

        // (1 + r)^-n, computed as 1 / (1 + r)^n
        BigDecimal growth = BigDecimal.ONE.add(r, MC).pow(n, MC);
        BigDecimal discount = BigDecimal.ONE.divide(growth, MC);
        return principal.multiply(r, MC).divide(BigDecimal.ONE.subtract(discount, MC), MC);
    }

    /**
     * The full month-by-month schedule.
     *
     * <p>Each month the interest is rounded to the cent. The last payment is
     * adjusted so the balance ends at exactly 0.00.
     */
    public static List<Payment> schedule(LoanTerms terms) {
        BigDecimal payment = monthlyPayment(terms);
        BigDecimal r = monthlyRate(terms);
        BigDecimal balance = terms.principal().setScale(CENTS, RoundingMode.HALF_UP);
        int n = terms.numberOfPayments();
        List<Payment> rows = new ArrayList<>(n);

        for (int month = 1; month <= n; month++) {
            BigDecimal interest = balance.multiply(r, MC).setScale(CENTS, RoundingMode.HALF_UP);
            BigDecimal principalPart = payment.subtract(interest);
            if (month == n || principalPart.compareTo(balance) > 0) {
                principalPart = balance;
            }
            balance = balance.subtract(principalPart);
            rows.add(new Payment(month, principalPart.add(interest), principalPart, interest, balance));
            if (balance.signum() == 0) {
                break;
            }
        }
        return List.copyOf(rows);
    }

    /** Builds a summary with the payment and totals from the schedule. */
    public static LoanSummary summarize(LoanTerms terms) {
        List<Payment> rows = schedule(terms);
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalInterest = BigDecimal.ZERO;
        for (Payment row : rows) {
            totalPaid = totalPaid.add(row.amount());
            totalInterest = totalInterest.add(row.interest());
        }
        return new LoanSummary(terms, monthlyPayment(terms), totalPaid, totalInterest, rows);
    }
}
