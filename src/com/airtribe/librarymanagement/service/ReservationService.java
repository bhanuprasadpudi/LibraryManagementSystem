package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.enums.BookStatus;
import com.airtribe.librarymanagement.exception.BookNotFoundException;
import com.airtribe.librarymanagement.exception.InvalidOperationException;
import com.airtribe.librarymanagement.exception.PatronNotFoundException;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.Patron;
import com.airtribe.librarymanagement.model.Reservation;
import com.airtribe.librarymanagement.observer.AvailabilityObserver;
import com.airtribe.librarymanagement.observer.AvailabilitySubject;
import com.airtribe.librarymanagement.observer.PatronNotificationObserver;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.repository.PatronRepository;
import com.airtribe.librarymanagement.repository.ReservationRepository;
import com.airtribe.librarymanagement.util.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ReservationService implements AvailabilitySubject {
    private static final Logger LOGGER = Logger.getLogger(ReservationService.class.getName());

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final NotificationService notificationService;
    private final Map<String, List<AvailabilityObserver>> observersByIsbn = new LinkedHashMap<>();

    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              PatronRepository patronRepository,
                              NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.notificationService = notificationService;
    }

    public Reservation reserveBook(String isbn, String patronId) {
        Book book = getBookOrThrow(isbn);
        Patron patron = getPatronOrThrow(patronId);

        if (book.getStatus() != BookStatus.BORROWED && book.getStatus() != BookStatus.RESERVED) {
            throw new InvalidOperationException("Only currently checked out books can be reserved.");
        }

        if (reservationRepository.containsActiveReservationForPatron(isbn, patronId)) {
            throw new InvalidOperationException("Patron " + patronId + " already has an active reservation for ISBN " + isbn);
        }

        Reservation reservation = new Reservation(IdGenerator.generateReservationId(), isbn, patronId, LocalDate.now());
        reservationRepository.add(reservation);
        patron.addReservation(reservation.getReservationId());
        patronRepository.update(patron);

        registerObserver(new PatronNotificationObserver(
                reservation.getReservationId(),
                patronId,
                isbn,
                notificationService
        ));

        LOGGER.info("Reservation created for patron " + patronId + " on ISBN " + isbn);
        return reservation;
    }

    public Reservation cancelReservation(String reservationId) {
        Reservation reservation = reservationRepository.removeActiveById(reservationId);
        if (reservation == null) {
            throw new InvalidOperationException("Active reservation with ID " + reservationId + " not found.");
        }

        reservation.cancel();

        Patron patron = getPatronOrThrow(reservation.getPatronId());
        patron.removeReservation(reservationId);
        patronRepository.update(patron);

        removeObserver(reservationId);
        LOGGER.info("Reservation cancelled: " + reservationId);
        return reservation;
    }

    public Reservation fulfillNextReservation(String isbn) {
        Reservation reservation = reservationRepository.dequeueNext(isbn);
        if (reservation == null) {
            return null;
        }

        reservation.fulfill();

        Patron patron = getPatronOrThrow(reservation.getPatronId());
        patron.removeReservation(reservation.getReservationId());
        patronRepository.update(patron);

        removeObserver(reservation.getReservationId());
        LOGGER.info("Reservation fulfilled for ISBN " + isbn + " -> patron " + reservation.getPatronId());
        return reservation;
    }

    public void notifyNextReservation(String isbn) {
        Reservation next = reservationRepository.peekNextReservation(isbn);
        if (next == null) {
            return;
        }

        List<AvailabilityObserver> observers = observersByIsbn.getOrDefault(isbn, new ArrayList<>());
        for (AvailabilityObserver observer : observers) {
            if (observer.getReservationId().equals(next.getReservationId())) {
                observer.update(isbn);
                return;
            }
        }

        notificationService.notifyReservationReady(
                next.getPatronId(),
                isbn,
                "Reserved book " + isbn + " is now available."
        );
    }

    public boolean hasReservations(String isbn) {
        return reservationRepository.getQueueSize(isbn) > 0;
    }

    public String getNextReservationPatronId(String isbn) {
        Reservation next = reservationRepository.peekNextReservation(isbn);
        return next == null ? null : next.getPatronId();
    }

    public List<Reservation> getReservationsForBook(String isbn) {
        return reservationRepository.findByBookIsbn(isbn);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public void registerObserver(AvailabilityObserver observer) {
        observersByIsbn.computeIfAbsent(observer.getIsbn(), key -> new ArrayList<>()).add(observer);
    }

    @Override
    public void removeObserver(String reservationId) {
        Iterator<Map.Entry<String, List<AvailabilityObserver>>> iterator = observersByIsbn.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, List<AvailabilityObserver>> entry = iterator.next();
            entry.getValue().removeIf(observer -> observer.getReservationId().equals(reservationId));
            if (entry.getValue().isEmpty()) {
                iterator.remove();
            }
        }
    }

    @Override
    public void notifyObservers(String isbn) {
        List<AvailabilityObserver> observers = observersByIsbn.getOrDefault(isbn, new ArrayList<>());
        for (AvailabilityObserver observer : observers) {
            observer.update(isbn);
        }
    }

    private Book getBookOrThrow(String isbn) {
        Book book = bookRepository.findByIsbn(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book with ISBN " + isbn + " not found.");
        }
        return book;
    }

    private Patron getPatronOrThrow(String patronId) {
        Patron patron = patronRepository.findById(patronId);
        if (patron == null) {
            throw new PatronNotFoundException("Patron with ID " + patronId + " not found.");
        }
        return patron;
    }
}