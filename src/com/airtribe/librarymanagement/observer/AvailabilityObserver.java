package com.airtribe.librarymanagement.observer;

public interface AvailabilityObserver {
    void update(String isbn);

    String getReservationId();

    String getPatronId();

    String getIsbn();
}