package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.enums.BookStatus;
import com.airtribe.librarymanagement.exception.BookNotFoundException;
import com.airtribe.librarymanagement.exception.InvalidOperationException;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.LibraryBranch;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.repository.BranchRepository;
import com.airtribe.librarymanagement.repository.LoanRepository;
import com.airtribe.librarymanagement.repository.ReservationRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class BranchService {
    private static final Logger LOGGER = Logger.getLogger(BranchService.class.getName());

    private final BranchRepository branchRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;

    public BranchService(BranchRepository branchRepository,
                         BookRepository bookRepository,
                         LoanRepository loanRepository,
                         ReservationRepository reservationRepository) {
        this.branchRepository = branchRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
    }

    public void addBranch(LibraryBranch branch) {
        branchRepository.add(branch);
    }

    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        Book book = getBookOrThrow(isbn);
        LibraryBranch fromBranch = getBranchOrThrow(fromBranchId);
        LibraryBranch toBranch = getBranchOrThrow(toBranchId);

        if (!fromBranchId.equals(book.getBranchId())) {
            throw new InvalidOperationException("Book " + isbn + " does not belong to branch " + fromBranchId);
        }
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new InvalidOperationException("Only available books can be transferred.");
        }
        if (loanRepository.findActiveLoanByBookIsbn(isbn) != null) {
            throw new InvalidOperationException("Cannot transfer a book with an active loan.");
        }
        if (reservationRepository.hasActiveReservations(isbn)) {
            throw new InvalidOperationException("Cannot transfer a book with active reservations.");
        }

        fromBranch.removeBook(isbn);
        toBranch.addBook(isbn);
        book.setBranchId(toBranchId);

        LOGGER.info("Transferred ISBN " + isbn + " from " + fromBranchId + " to " + toBranchId);
    }

    public List<Book> getBooksAtBranch(String branchId) {
        getBranchOrThrow(branchId);
        List<Book> result = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (branchId.equals(book.getBranchId())) {
                result.add(book);
            }
        }
        return result;
    }

    public List<LibraryBranch> getAllBranches() {
        return branchRepository.findAll();
    }

    private Book getBookOrThrow(String isbn) {
        Book book = bookRepository.findByIsbn(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book with ISBN " + isbn + " not found.");
        }
        return book;
    }

    private LibraryBranch getBranchOrThrow(String branchId) {
        LibraryBranch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new InvalidOperationException("Branch " + branchId + " not found.");
        }
        return branch;
    }
}