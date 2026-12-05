package com.airtribe.learntrack.util;

import com.airtribe.learntrack.exception.InvalidInputException;

public final class InputValidator {
    private InputValidator() {
    }

    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(field + " must not be empty.");
        }
        return value.trim();
    }

    public static int requirePositive(int value, String field) {
        if (value <= 0) {
            throw new InvalidInputException(field + " must be greater than zero.");
        }
        return value;
    }

    public static String optionalEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "";
        }
        String cleaned = email.trim();
        if (!cleaned.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new InvalidInputException("Enter a valid email address or leave it blank.");
        }
        return cleaned;
    }
}
