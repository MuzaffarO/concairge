package com.example.concairge.common.util;

import com.example.concairge.common.constants.ErrorCodes;
import com.example.concairge.common.exception.ValidationException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$");

    private ValidationUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static void validateDateRange(LocalDate startDate, LocalDate endDate) {
        Map<String, String> errors = new HashMap<>();

        if (startDate == null) {
            errors.put("startDate", "Start date is required");
        }
        if (endDate == null) {
            errors.put("endDate", "End date is required");
        }

        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                errors.put("dateRange", "Start date must be before end date");
            }
            if (startDate.isBefore(LocalDate.now())) {
                errors.put("startDate", "Start date must be in the future");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(ErrorCodes.VALIDATION_ERROR, "Date validation failed", errors);
        }
    }

    public static void validatePositiveAmount(Double amount, String fieldName) {
        Map<String, String> errors = new HashMap<>();

        if (amount == null) {
            errors.put(fieldName, fieldName + " is required");
        } else if (amount <= 0) {
            errors.put(fieldName, fieldName + " must be positive");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(ErrorCodes.VALIDATION_ERROR, "Amount validation failed", errors);
        }
    }
}
