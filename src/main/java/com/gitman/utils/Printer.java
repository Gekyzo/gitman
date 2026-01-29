package com.gitman.utils;

public class Printer {

    public static void println(String message) {
        System.out.println(message);
    }

    public static void print(String message) {
        System.out.print(message);
    }

    public static void error(String message) {
        System.err.println(Text.red(message));
    }

    public static void success(String message) {
        System.out.println(Text.green(message));
    }

    public static void warn(String message) {
        System.out.println(Text.yellow(message));
    }

    public static void info(String message) {
        System.out.println(Text.cyan(message));
    }
}
