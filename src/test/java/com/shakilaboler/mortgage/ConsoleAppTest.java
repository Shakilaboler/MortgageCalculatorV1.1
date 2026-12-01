package com.shakilaboler.mortgage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ConsoleAppTest {

    private record Result(int code, String output) {
    }

    private static Result run(String input, String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        int code = new ConsoleApp(new BufferedReader(new StringReader(input)), out).run(args);
        return new Result(code, bytes.toString(StandardCharsets.UTF_8));
    }

    @Test
    void interactiveRun() {
        Result r = run("200000\n6.5\n30\n");
        assertEquals(ConsoleApp.OK, r.code());
        assertTrue(r.output().contains("Monthly payment:    $1,264.14"), r.output());
    }

    @Test
    void retriesAfterBadInput() {
        Result r = run("abc\n200,000\nhigh\n6.5%\nthirty\n30\n");
        assertEquals(ConsoleApp.OK, r.code());
        assertTrue(r.output().contains("Please enter a valid amount"), r.output());
        assertTrue(r.output().contains("Please enter a valid interest rate"), r.output());
        assertTrue(r.output().contains("Please enter a whole number of years"), r.output());
        assertTrue(r.output().contains("$1,264.14"), r.output());
    }

    @Test
    void outOfRangeValuesAreRejectedRightAway() {
        Result r = run("0\n200000\n31\n6.5\n60\n30\n");
        assertEquals(ConsoleApp.OK, r.code());
        assertTrue(r.output().contains("Principal must be greater than 0."), r.output());
        assertTrue(r.output().contains("Interest rate must be between 0 and 30 percent."), r.output());
        assertTrue(r.output().contains("Period must be between 1 and 50 years."), r.output());
        assertTrue(r.output().contains("$1,264.14"), r.output());
    }

    @Test
    void zeroPercentLoanWorks() {
        // The old version refused a 0% rate.
        Result r = run("", "120000", "0", "10");
        assertEquals(ConsoleApp.OK, r.code());
        assertTrue(r.output().contains("Monthly payment:    $1,000.00"), r.output());
    }

    @Test
    void endOfInputExitsCleanly() {
        // The old version crashed with NoSuchElementException here.
        Result r = run("200000\n");
        assertEquals(ConsoleApp.NO_INPUT, r.code());
        assertTrue(r.output().contains("No input received."), r.output());
    }

    @Test
    void argumentsMode() {
        Result r = run("", "200000", "6.5", "30");
        assertEquals(ConsoleApp.OK, r.code());
        assertTrue(r.output().contains("$1,264.14"), r.output());
        assertTrue(r.output().contains("360 payments"), r.output());
    }

    @Test
    void argumentsModeRejectsBadValues() {
        Result r = run("", "200000", "45", "30");
        assertEquals(ConsoleApp.BAD_INPUT, r.code());
        assertTrue(r.output().contains("Interest rate must be between 0 and 30 percent."), r.output());
    }

    @Test
    void wrongArgumentCountShowsUsage() {
        Result r = run("", "200000", "6.5");
        assertEquals(ConsoleApp.BAD_INPUT, r.code());
        assertTrue(r.output().startsWith("Usage:"), r.output());
    }

    @Test
    void scheduleFlagPrintsOneRowPerYear() {
        Result r = run("", "200000", "6.5", "30", "--schedule");
        assertEquals(ConsoleApp.OK, r.code());
        assertTrue(r.output().contains("Year"), r.output());
        long yearRows = r.output().lines().filter(line -> line.matches("^\\d+\\s+\\$.*")).count();
        assertEquals(30, yearRows);
        assertTrue(r.output().contains("$0.00"), r.output());
    }
}
