package com.airtribe.librarymanagement.model;

import com.airtribe.librarymanagement.enums.ReservationStatus;

import java.time.LocalDate;
import java.util.Objects;

public class Reservation {
    private final String reservationId;
    private final String isbn;
    private final String patronId;
    private final LocalDate reservationDate;
    private ReservationStatus status;
    private int queuePosition;

    public Reservation(String reservationId, String isbn, String patronId, LocalDate reservationDate) {
        this.reservationId = reservationId;
        this.isbn = isbn;
        this.patronId = patronId;
        this.reservationDate = reservationDate;
        this.status = ReservationStatus.ACTIVE;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPatronId() {
        return patronId;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(int queuePosition) {
        this.queuePosition = queuePosition;
    }

    public void fulfill() {
        this.status = ReservationStatus.FULFILLED;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public void expire() {
        this.status = ReservationStatus.EXPIRED;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId='" + reservationId + '\'' +
                ", isbn='" + isbn + '\'' +
                ", patronId='" + patronId + '\'' +
                ", reservationDate=" + reservationDate +
                ", status=" + status +
                ", queuePosition=" + queuePosition +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation that = (Reservation) o;
        return Objects.equals(reservationId, that.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }
}