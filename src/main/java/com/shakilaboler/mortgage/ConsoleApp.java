package com.shakilaboler.mortgage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

/**
 * The command line front end. It only reads input and prints output.
 * All math lives in {@link MortgageCalculator}.
 *
 * <p>Usage:
 * <pre>
 *   mortgage                          ask for each value
 *   mortgage 200000 6.5 30            calculate from arguments
 *   mortgage 200000 6.5 30 --schedule also print a yearly schedule
 * </pre>
 */
public final class ConsoleApp {

    static final int OK = 0;
    static final int BAD_INPUT = 1;
    static final int NO_INPUT = 2;

    private static final String USAGE =
            "Usage: mortgage [principal rate years] [--schedule]";

    private final BufferedReader in;
    private final PrintStream out;
    private final NumberFormat money = NumberFormat.getCurrencyInstance(Locale.US);

    public ConsoleApp(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /** Runs the app and returns a process exit code. */
    public int run(String[] args) {
        List<String> values = new ArrayList<>();
        boolean showSchedule = false;
        for (String arg : args) {
            switch (arg) {
                case "--schedule", "-s" -> showSchedule = true;
                case "--help", "-h" -> {
                    out.println(USAGE);
                    return OK;
                }
                default -> values.add(arg);
            }
        }

        LoanTerms terms;
        if (values.isEmpty()) {
            Optional<LoanTerms> asked = askForTerms();
            if (asked.isEmpty()) {
                out.println();
                out.println("No input received. Exiting.");
                return NO_INPUT;
            }
            terms = asked.get();
        } else if (values.size() == 3) {
            try {
                terms = new LoanTerms(
                        InputParser.parseMoney(values.get(0)),
                        InputParser.parseRate(values.get(1)),
                        InputParser.parseYears(values.get(2)));
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
                return BAD_INPUT;
            }
        } else {
            out.println(USAGE);
            return BAD_INPUT;
        }

        print(MortgageCalculator.summarize(terms), showSchedule);
        return OK;
    }

    private Optional<LoanTerms> askForTerms() {
        Optional<BigDecimal> principal = ask("Principal: ",
                text -> LoanTerms.validatePrincipal(InputParser.parseMoney(text)));
        if (principal.isEmpty()) {
            return Optional.empty();
        }
        Optional<BigDecimal> rate = ask("Annual Interest Rate (%): ",
                text -> LoanTerms.validateRate(InputParser.parseRate(text)));
        if (rate.isEmpty()) {
            return Optional.empty();
        }
        Optional<Integer> years = ask("Period (Years): ",
                text -> LoanTerms.validateYears(InputParser.parseYears(text)));
        return years.map(y -> new LoanTerms(principal.get(), rate.get(), y));
    }

    /** Asks until the answer is valid. Returns empty when input ends. */
    private <T> Optional<T> ask(String prompt, Function<String, T> parser) {
        while (true) {
            out.print(prompt);
            out.flush();
            String line = readLine();
            if (line == null) {
                return Optional.empty();
            }
            try {
                return Optional.of(parser.apply(line));
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void print(LoanSummary summary, boolean showSchedule) {
        LoanTerms terms = summary.terms();
        out.println();
        out.println("Principal:          " + money.format(terms.principal()));
        out.println("Annual rate:        " + terms.annualRatePercent().stripTrailingZeros().toPlainString() + "%");
        out.println("Period:             " + terms.years() + " years (" + terms.numberOfPayments() + " payments)");
        out.println("Monthly payment:    " + money.format(summary.monthlyPayment()));
        out.println("Total paid:         " + money.format(summary.totalPaid()));
        out.println("Total interest:     " + money.format(summary.totalInterest()));

        if (showSchedule) {
            printYearlySchedule(summary.schedule());
        }
    }

    private void printYearlySchedule(List<Payment> rows) {
        out.println();
        out.printf("%-6s %16s %16s %18s%n", "Year", "Principal", "Interest", "Balance");
        BigDecimal yearPrincipal = BigDecimal.ZERO;
        BigDecimal yearInterest = BigDecimal.ZERO;
        for (Payment row : rows) {
            yearPrincipal = yearPrincipal.add(row.principal());
            yearInterest = yearInterest.add(row.interest());
            boolean endOfYear = row.month() % LoanTerms.MONTHS_PER_YEAR == 0;
            boolean last = row == rows.get(rows.size() - 1);
            if (endOfYear || last) {
                int year = (row.month() + LoanTerms.MONTHS_PER_YEAR - 1) / LoanTerms.MONTHS_PER_YEAR;
                out.printf("%-6d %16s %16s %18s%n", year, money.format(yearPrincipal),
                        money.format(yearInterest), money.format(row.remainingBalance()));
                yearPrincipal = BigDecimal.ZERO;
                yearInterest = BigDecimal.ZERO;
            }
        }
    }
}
