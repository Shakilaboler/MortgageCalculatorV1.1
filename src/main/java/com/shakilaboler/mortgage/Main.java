package com.shakilaboler.mortgage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Entry point. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        int code = new ConsoleApp(in, System.out).run(args);
        if (code != ConsoleApp.OK) {
            System.exit(code);
        }
    }
}
