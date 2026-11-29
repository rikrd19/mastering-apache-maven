package com.company;

public final class StringUtils {

    private StringUtils() {
    }

    public static String capitalize(String input) {
        if (isBlank(input)) {
            return input;
        }

        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    public static boolean isBlank(String input) {
        return input == null || input.trim().isEmpty();
    }
}
