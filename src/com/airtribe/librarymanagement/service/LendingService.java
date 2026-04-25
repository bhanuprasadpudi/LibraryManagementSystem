package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.enums.BookStatus;
import com.airtribe.librarymanagement.enums.LoanStatus;
import com.airtribe.librarymanagement.exception.BookNotFoundException;
import com.airtribe.librarymanagement.exception.BookUnavailableException;
import com.airtribe.librarymanagement.exception.InvalidOperationException;
import com.airtribe.librarymanagement.exception.PatronNotFoundException;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.Loan;
import com.airtribe.librarymanagement.model.Patron;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.repository.LoanRepository;
import com.airtribe.librarymanagement.repository.PatronRepository;
import com.airtribe.librarymanagement.util.DateUtil;
import com.airtribe.librarymanagement.util.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class LendingService {
    private static final Logger LOGGER = Logger.getLogger(LendingService.class.getName());
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private final ReservationService reservationService;
    private final NotificationService notificationService;

    public LendingService(BookRepository bookRepository,
                          PatronRepository patronRepository,
                          LoanRepository loanRepository,
                          ReservationService reservationService,
                          NotificationService notificationService) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
        this.reservationService = reservationService;
        this.notificationService = notificationService;
    }

    public Loan checkoutBook(String isbn, String patronId) {
        Book book = getBookOrThrow(isbn);
        Patron patron = getPatronOrThrow(patronId);

        if (book.getStatus() == BookStatus.LOST || book.getStatus() == BookStatus.DAMAGED) {
            throw new InvalidOperationException("Book " + isbn + " cannot be checked out because it is " + book.getStatus());
        }

        Loan activeLoan = loanRepository.findActiveLoanByBookIsbn(isbn);
        if (activeLoan != null) {
            throw new BookUnavailableException("Book " + isbn + " already has an active loan.");
        }

        boolean hasReservations = reservationService.hasReservations(isbn);
        String nextPatronId = hasReservations ? reservationService.getNextReservationPatronId(isbn) : null;

        if (hasReservations && !patronId.equals(nextPatronId)) {
            throw new BookUnavailableException("Book " + isbn + " is reserved for another patron.");
        }

        if (book.getStatus() == BookStatus.BORROWED) {
            throw new BookUnavailableException("Book " + isbn + " is currently borrowed.");
        }

        if (book.getStatus() == BookStatus.RESERVED && !hasReservations) {
            throw new BookUnavailableException("Book " + isbn + " is reserved.");
        }

        Loan loan = new Loan(
                IdGenerator.generateLoanId(),
                isbn,
                patronId,
                LocalDate.now(),
                DateUtil.calculateDueDate(LocalDate.now(), DEFAULT_LOAN_DAYS)
        );

        loanRepository.add(loan);
        patron.addActiveLoan(loan.getLoanId());
        patron.addBorrowingHistory(loan.getLoanId());
        patronRepository.update(patron);

        book.markAsBorrowed();

        if (hasReservations) {
            reservationService.fulfillNextReservation(isbn);
        }

        LOGGER.info("Book checked out: ISBN " + isbn + " by patron " + patronId);
        return loan;
    }

    public Loan returnBook(String isbn, String patronId) {
        Book book = getBookOrThrow(isbn);
        Patron patron = getPatronOrThrow(patronId);

        Loan activeLoan = loanRepository.findActiveLoanByBookIsbn(isbn);
        if (activeLoan == null) {
            throw new InvalidOperationException("No active loan found for ISBN " + isbn);
        }
        if (!activeLoan.getPatronId().equals(patronId)) {
            throw new InvalidOperationException("Book " + isbn + " was not borrowed by patron " + patronId);
        }

        activeLoan.markReturned(LocalDate.now());
        loanRepository.update(activeLoan);

        patron.removeActiveLoan(activeLoan.getLoanId());
        patronRepository.update(patron);

        if (reservationService.hasReservations(isbn)) {
            book.markAsReserved();
            reservationService.notifyNextReservation(isbn);
        } else {
            book.markAsAvailable();
        }

        LOGGER.info("Book returned: ISBN " + isbn + " by patron " + patronId);
        return activeLoan;
    }

    public void processOverdueLoans() {
        List<Loan> allLoans = loanRepository.findAll();
        for (Loan loan : allLoans) {
            if (loan.getStatus() == LoanStatus.ACTIVE && loan.isOverdue()) {
                loan.markOverdue();
                loanRepository.update(loan);
                notificationService.notifyOverdue(
                        loan.getPatronId(),
                        loan.getIsbn(),
                        "Your loan for ISBN " + loan.getIsbn() + " is overdue by " + loan.getDaysOverdue() + " day(s)."
                );
            }
        }
    }

    public List<Loan> getActiveLoansByPatron(String patronId) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loanRepository.findByPatronId(patronId)) {
            if (loan.isActive()) {
                result.add(loan);
            }
        }
        return result;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loanRepository.findAll()) {
            if (loan.getStatus() == LoanStatus.ACTIVE && loan.isOverdue()) {
                result.add(loan);
            }
        }
        return result;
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