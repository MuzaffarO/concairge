package com.example.concairge.common.constants;

public final class ErrorCodes {

    private ErrorCodes() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // General
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String CONFLICT = "CONFLICT";

    // Auth
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String TOKEN_EXPIRED = "TOKEN_EXPIRED";
    public static final String TOKEN_INVALID = "TOKEN_INVALID";
    public static final String EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS";
    public static final String LOGIN_ALREADY_EXISTS = "LOGIN_ALREADY_EXISTS";
    public static final String EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED";
    public static final String VERIFICATION_TOKEN_EXPIRED = "VERIFICATION_TOKEN_EXPIRED";
    public static final String VERIFICATION_TOKEN_INVALID = "VERIFICATION_TOKEN_INVALID";

    // User
    public static final String USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String PROFILE_NOT_FOUND = "PROFILE_NOT_FOUND";
    public static final String PROFILE_INCOMPLETE = "PROFILE_INCOMPLETE";

    // Apartment
    public static final String APARTMENT_NOT_FOUND = "APARTMENT_NOT_FOUND";
    public static final String APARTMENT_NOT_AVAILABLE = "APARTMENT_NOT_AVAILABLE";
    public static final String NOT_APARTMENT_OWNER = "NOT_APARTMENT_OWNER";

    // Booking
    public static final String BOOKING_NOT_FOUND = "BOOKING_NOT_FOUND";
    public static final String BOOKING_DATES_INVALID = "BOOKING_DATES_INVALID";
    public static final String BOOKING_OVERLAP = "BOOKING_OVERLAP";
    public static final String BOOKING_ALREADY_APPROVED = "BOOKING_ALREADY_APPROVED";
    public static final String BOOKING_ALREADY_REJECTED = "BOOKING_ALREADY_REJECTED";
    public static final String BOOKING_PAYMENT_EXPIRED = "BOOKING_PAYMENT_EXPIRED";
    public static final String NOT_BOOKING_OWNER = "NOT_BOOKING_OWNER";
    public static final String NOT_BOOKING_RENTER = "NOT_BOOKING_RENTER";

    // Payment
    public static final String PAYMENT_NOT_FOUND = "PAYMENT_NOT_FOUND";
    public static final String PAYMENT_FAILED = "PAYMENT_FAILED";
    public static final String PAYMENT_ALREADY_PROCESSED = "PAYMENT_ALREADY_PROCESSED";
    public static final String PAYPAL_ERROR = "PAYPAL_ERROR";

    // AI
    public static final String AI_SERVICE_ERROR = "AI_SERVICE_ERROR";
    public static final String AI_TIMEOUT = "AI_TIMEOUT";
    public static final String CHAT_SESSION_NOT_FOUND = "CHAT_SESSION_NOT_FOUND";

    // Notification
    public static final String NOTIFICATION_SEND_FAILED = "NOTIFICATION_SEND_FAILED";

    // Scraper
    public static final String SCRAPER_ERROR = "SCRAPER_ERROR";
    public static final String DUPLICATE_IMPORT = "DUPLICATE_IMPORT";
}
