package com.airtribe.librarymanagement.observer;

public interface AvailabilitySubject {
    void registerObserver(AvailabilityObserver observer);

    void removeObserver(String reservationId);

    void notifyObservers(String isbn);
}