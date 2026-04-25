package com.airtribe.librarymanagement.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class DateUtil {
    private DateUtil() {
    }

    public static LocalDate calculateDueDate(LocalDate checkoutDate, int loanDays) {
        return checkoutDate.plusDays(loanDays);
    }

    public static boolean isOverdue(LocalDate dueDate, LocalDate referenceDate) {
        return referenceDate.isAfter(dueDate);
    }

    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
}