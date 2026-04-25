package com.airtribe.librarymanagement.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Patron {
    private final String patronId;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private final List<String> activeLoanIds;
    private final List<String> borrowingHistoryLoanIds;
    private final List<String> reservationIds;

    public Patron(String patronId, String name, String email, String phoneNumber, String address) {
        this.patronId = patronId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.activeLoanIds = new ArrayList<>();
        this.borrowingHistoryLoanIds = new ArrayList<>();
        this.reservationIds = new ArrayList<>();
    }

    public String getPatronId() {
        return patronId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public List<String> getActiveLoanIds() {
        return Collections.unmodifiableList(activeLoanIds);
    }

    public List<String> getBorrowingHistoryLoanIds() {
        return Collections.unmodifiableList(borrowingHistoryLoanIds);
    }

    public List<String> getReservationIds() {
        return Collections.unmodifiableList(reservationIds);
    }

    public void updateContactInfo(String name, String email, String phoneNumber, String address) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
    }

    public void addActiveLoan(String loanId) {
        if (!activeLoanIds.contains(loanId)) {
            activeLoanIds.add(loanId);
        }
    }

    public void removeActiveLoan(String loanId) {
        activeLoanIds.remove(loanId);
    }

    public void addBorrowingHistory(String loanId) {
        if (!borrowingHistoryLoanIds.contains(loanId)) {
            borrowingHistoryLoanIds.add(loanId);
        }
    }

    public void addReservation(String reservationId) {
        if (!reservationIds.contains(reservationId)) {
            reservationIds.add(reservationId);
        }
    }

    public void removeReservation(String reservationId) {
        reservationIds.remove(reservationId);
    }

    @Override
    public String toString() {
        return "Patron{" +
                "patronId='" + patronId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron)) return false;
        Patron patron = (Patron) o;
        return Objects.equals(patronId, patron.patronId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patronId);
    }
}