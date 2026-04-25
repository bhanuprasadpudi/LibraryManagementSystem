package com.airtribe.librarymanagement.observer;

import com.airtribe.librarymanagement.service.NotificationService;

public class PatronNotificationObserver implements AvailabilityObserver {
    private final String reservationId;
    private final String patronId;
    private final String isbn;
    private final NotificationService notificationService;

    public PatronNotificationObserver(String reservationId, String patronId, String isbn, NotificationService notificationService) {
        this.reservationId = reservationId;
        this.patronId = patronId;
        this.isbn = isbn;
        this.notificationService = notificationService;
    }

    @Override
    public void update(String isbn) {
        notificationService.notifyReservationReady(
                patronId,
                isbn,
                "Reserved book " + isbn + " is now available for reservation " + reservationId
        );
    }

    @Override
    public String getReservationId() {
        return reservationId;
    }

    @Override
    public String getPatronId() {
        return patronId;
    }

    @Override
    public String getIsbn() {
        return isbn;
    }
}