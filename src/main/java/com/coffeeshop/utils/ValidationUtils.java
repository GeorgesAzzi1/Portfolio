package com.coffeeshop.utils;

import java.util.Objects;

public final class ValidationUtils {
    private ValidationUtils() {
    }

    public static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    public static void requirePositive(double value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
    }

    public static void requireNonNegative(int value, String field) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " must be zero or greater");
        }
    }

    public static <T> T requireNonNull(T object, String field) {
        return Objects.requireNonNull(object, field + " is required");
    }
}
