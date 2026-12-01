package com.shakilaboler.mortgage;

import java.math.BigDecimal;

/**
 * One row of an amortization schedule.
 *
 * @param month            payment number, starting at 1
 * @param amount           total paid this month
 * @param principal        part of the payment that lowers the balance
 * @param interest         part of the payment that is interest
 * @param remainingBalance balance left after this payment
 */
public record Payment(int month, BigDecimal amount, BigDecimal principal, BigDecimal interest,
                      BigDecimal remainingBalance) {
}
