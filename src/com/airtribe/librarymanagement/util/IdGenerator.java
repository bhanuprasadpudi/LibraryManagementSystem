package com.airtribe.librarymanagement.util;

import java.util.UUID;

public final class IdGenerator {
    private IdGenerator() {
    }

    private static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    public static String generatePatronId() {
        return "P-" + shortId();
    }

    public static String generateLoanId() {
        return "L-" + shortId();
    }

    public static String generateReservationId() {
        return "R-" + shortId();
    }

    public static String generateNotificationId() {
        return "N-" + shortId();
    }
}