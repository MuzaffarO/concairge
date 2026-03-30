package com.example.concairge.common.constants;

public final class Constants {

    private Constants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // API Versioning
    public static final String API_V1 = "/api/v1";

    // JWT
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    // Cache Names
    public static final String AI_CACHE = "aiCache";
    public static final String USER_CACHE = "userCache";

    // RabbitMQ Queues
    public static final String QUEUE_BOOKING_CREATED = "booking.created";
    public static final String QUEUE_BOOKING_APPROVED = "booking.approved";
    public static final String QUEUE_BOOKING_REJECTED = "booking.rejected";
    public static final String QUEUE_PAYMENT_CREATED = "payment.created";
    public static final String QUEUE_PAYMENT_APPROVED = "payment.approved";
    public static final String QUEUE_PAYMENT_REJECTED = "payment.rejected";
    public static final String QUEUE_PAYMENT_REFUND = "payment.refund";
    public static final String QUEUE_NOTIFICATION_EMAIL = "notification.email";
    public static final String QUEUE_NOTIFICATION_ADMIN = "notification.admin";

    // RabbitMQ Exchanges
    public static final String EXCHANGE_BOOKING = "booking.exchange";
    public static final String EXCHANGE_PAYMENT = "payment.exchange";
    public static final String EXCHANGE_NOTIFICATION = "notification.exchange";

    // Date Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

    // Roles
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_PROPERTY_OWNER = "ROLE_PROPERTY_OWNER";
    public static final String ROLE_RENTER = "ROLE_RENTER";
}
