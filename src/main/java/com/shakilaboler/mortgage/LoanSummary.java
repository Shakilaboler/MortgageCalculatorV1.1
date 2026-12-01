package com.shakilaboler.mortgage;

import java.math.BigDecimal;
import java.util.List;

/**
 * The result of a calculation.
 *
 * @param terms          the loan inputs
 * @param monthlyPayment the regular monthly payment
 * @param totalPaid      sum of every payment, including the adjusted last one
 * @param totalInterest  sum of the interest in every payment
 * @param schedule       the month-by-month schedule
 */
public record LoanSummary(LoanTerms terms, BigDecimal monthlyPayment, BigDecimal totalPaid,
                          BigDecimal totalInterest, List<Payment> schedule) {

    public LoanSummary {
        schedule = List.copyOf(schedule);
    }
}
