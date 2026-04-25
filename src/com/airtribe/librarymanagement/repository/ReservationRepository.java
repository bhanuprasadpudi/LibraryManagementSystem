package com.airtribe.librarymanagement.repository;

import com.airtribe.librarymanagement.enums.ReservationStatus;
import com.airtribe.librarymanagement.model.Reservation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservationRepository {
    private final Map<String, Reservation> reservationsById = new HashMap<>();
    private final Map<String, Deque<Reservation>> queuesByIsbn = new HashMap<>();

    public void add(Reservation reservation) {
        reservationsById.put(reservation.getReservationId(), reservation);
        Deque<Reservation> queue = queuesByIsbn.computeIfAbsent(reservation.getIsbn(), key -> new ArrayDeque<>());
        reservation.setQueuePosition(queue.size() + 1);
        queue.addLast(reservation);
    }

    public Reservation findById(String reservationId) {
        return reservationsById.get(reservationId);
    }

    public List<Reservation> findByBookIsbn(String isbn) {
        Deque<Reservation> queue = queuesByIsbn.get(isbn);
        if (queue == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(queue);
    }

    public Reservation peekNextReservation(String isbn) {
        Deque<Reservation> queue = queuesByIsbn.get(isbn);
        return queue == null ? null : queue.peekFirst();
    }

    public Reservation dequeueNext(String isbn) {
        Deque<Reservation> queue = queuesByIsbn.get(isbn);
        if (queue == null || queue.isEmpty()) {
            return null;
        }
        Reservation reservation = queue.pollFirst();
        reindex(isbn);
        if (queue.isEmpty()) {
            queuesByIsbn.remove(isbn);
        }
        return reservation;
    }

    public Reservation removeActiveById(String reservationId) {
        Reservation reservation = reservationsById.get(reservationId);
        if (reservation == null) {
            return null;
        }

        Deque<Reservation> queue = queuesByIsbn.get(reservation.getIsbn());
        if (queue == null) {
            return null;
        }

        boolean removed = queue.removeIf(r -> r.getReservationId().equals(reservationId));
        if (!removed) {
            return null;
        }

        reindex(reservation.getIsbn());

        if (queue.isEmpty()) {
            queuesByIsbn.remove(reservation.getIsbn());
        }

        return reservation;
    }

    public boolean containsActiveReservationForPatron(String isbn, String patronId) {
        Deque<Reservation> queue = queuesByIsbn.get(isbn);
        if (queue == null) {
            return false;
        }
        for (Reservation reservation : queue) {
            if (reservation.getPatronId().equals(patronId) && reservation.getStatus() == ReservationStatus.ACTIVE) {
                return true;
            }
        }
        return false;
    }

    public int getQueueSize(String isbn) {
        Deque<Reservation> queue = queuesByIsbn.get(isbn);
        return queue == null ? 0 : queue.size();
    }

    public boolean hasActiveReservations(String isbn) {
        return getQueueSize(isbn) > 0;
    }

    public List<Reservation> findAll() {
        return new ArrayList<>(reservationsById.values());
    }

    private void reindex(String isbn) {
        Deque<Reservation> queue = queuesByIsbn.get(isbn);
        if (queue == null) {
            return;
        }
        int position = 1;
        for (Reservation reservation : queue) {
            reservation.setQueuePosition(position++);
        }
    }
}