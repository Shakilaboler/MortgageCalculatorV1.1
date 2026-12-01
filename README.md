# Mortgage Calculator

[![CI](https://github.com/Shakilaboler/MortgageCalculatorV1.1/actions/workflows/ci.yml/badge.svg)](https://github.com/Shakilaboler/MortgageCalculatorV1.1/actions/workflows/ci.yml)

A command line mortgage calculator written in Java 21.
It works out the monthly payment for a fixed-rate loan.
It also shows the total paid, the total interest and an optional yearly amortization schedule.

Author: Shakila Boler

## Version 2 upgrade

Version 1 was a single `Main` class from 2023.
Version 2 keeps the same idea and fixes its problems.

### Bugs fixed

- **Crash at end of input.** Version 1 threw `NoSuchElementException` when input ended (for example a piped file or Ctrl+D). Version 2 exits cleanly with a message and exit code 2.
- **0% loans were refused.** Version 1 required a rate above 0. A 0% loan is valid, but the formula divides by zero at 0%. Version 2 handles it as principal divided by the number of payments.
- **Misleading error for long periods.** Years were stored in a `byte`, so `200` failed with "Please enter a valid number". Version 2 reads a normal `int` and says "Period must be between 1 and 50 years."
- **No upper limit on the period.** Any positive byte was accepted. Version 2 allows 1 to 50 years.
- **Principal had to be a whole number.** `200,000` and `$250,000.50` were rejected. Version 2 accepts commas, a dollar sign and cents.
- **Float money math.** The rate and payment used `float` and `double`. Version 2 uses `BigDecimal` for all money and rounds each payment to the cent, half up.
- **Currency depended on the computer's locale.** The output could show euros or another symbol. Version 2 always formats US dollars.
- **`./gradlew` was not executable** in git, so it failed on macOS, Linux and CI. Version 2 fixes the file mode.

### What changed and why

- **Java 21 and Gradle 8.10.2.** Version 1 used Java 11 and Gradle 7.4.
- **Separate logic from input and output.** The math lives in `MortgageCalculator`. Input parsing lives in `InputParser`. The console flow lives in `ConsoleApp`. This makes each part easy to test.
- **Records for data.** `LoanTerms`, `Payment` and `LoanSummary` are records. `LoanTerms` checks every rule when it is built, so invalid terms cannot exist.
- **Clear validation messages.** Each prompt checks its own value and asks again with a specific reason.
- **Amortization schedule.** `MortgageCalculator.schedule` builds every monthly payment. The last payment is adjusted so the balance ends at exactly $0.00.
- **Arguments mode.** You can pass `principal rate years` on the command line. Add `--schedule` for a yearly table.
- **Unit tests.** 51 JUnit 5 tests cover the formula, known payment values, edge cases, parsing and the console flow.
- **Continuous integration.** A GitHub Actions workflow runs the tests and a smoke test on every push and pull request.
- **Repository cleanup.** IntelliJ `.idea` files were removed from git and ignored.

## The formula

```
M = P * r / (1 - (1 + r)^-n)
```

- `P` is the principal.
- `r` is the monthly rate, the annual percent divided by 100 and by 12.
- `n` is the number of monthly payments, years times 12.

Check: $200,000 at 6.5% for 30 years gives $1,264.14 a month.
This value is a unit test.

## Requirements

- JDK 21 or newer.
- No other installs. The Gradle wrapper downloads Gradle.

## Build, test and run

```bash
./gradlew test                                  # run the unit tests
./gradlew run --args="200000 6.5 30"            # calculate from arguments
./gradlew run --args="200000 6.5 30 --schedule" # add a yearly schedule
./gradlew run -q --console=plain                # answer the prompts
```

To build a launcher script:

```bash
./gradlew installDist
build/install/mortgage/bin/mortgage 200000 6.5 30
```

On Windows use `gradlew.bat` and `build\install\mortgage\bin\mortgage.bat`.

Rules for input:

- Principal: greater than 0 and at most 1,000,000,000. Commas, `$` and cents are fine.
- Annual rate: 0 to 30 percent. A trailing `%` is fine.
- Period: a whole number of years from 1 to 50.

## Sample run

```
$ mortgage
Principal: 200,000
Annual Interest Rate (%): 6.5
Period (Years): 30

Principal:          $200,000.00
Annual rate:        6.5%
Period:             30 years (360 payments)
Monthly payment:    $1,264.14
Total paid:         $455,085.82
Total interest:     $255,085.82
```

With a bad value:

```
$ mortgage
Principal: abc
Please enter a valid amount, for example 200000 or 200,000.
Principal: 200000
Annual Interest Rate (%): 45
Interest rate must be between 0 and 30 percent.
Annual Interest Rate (%): 6.5
Period (Years): 30
...
```

With a schedule (first rows):

```
$ mortgage 200000 6.5 30 --schedule
...
Year          Principal         Interest            Balance
1             $2,235.50       $12,934.18        $197,764.50
2             $2,385.23       $12,784.45        $195,379.27
3             $2,544.97       $12,624.71        $192,834.30
```

Total paid is a little less than 360 times the payment.
The payment is rounded up to the cent, so the last payment is smaller.

## Project layout

```
src/main/java/com/shakilaboler/mortgage/
  Main.java                entry point
  ConsoleApp.java          prompts, arguments and output
  InputParser.java         text to numbers
  LoanTerms.java           validated loan inputs (record)
  MortgageCalculator.java  payment and schedule math
  Payment.java             one schedule row (record)
  LoanSummary.java         result with totals (record)
src/test/java/com/shakilaboler/mortgage/
  unit tests for each class
```
