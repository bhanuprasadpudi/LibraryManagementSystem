package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.exception.BookNotFoundException;
import com.airtribe.librarymanagement.exception.InvalidOperationException;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.LibraryBranch;
import com.airtribe.librarymanagement.model.Loan;
import com.airtribe.librarymanagement.model.Notification;
import com.airtribe.librarymanagement.model.Patron;
import com.airtribe.librarymanagement.model.Reservation;
import com.airtribe.librarymanagement.enums.SearchType;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.repository.BranchRepository;
import com.airtribe.librarymanagement.repository.LoanRepository;
import com.airtribe.librarymanagement.repository.PatronRepository;
import com.airtribe.librarymanagement.repository.ReservationRepository;

import java.util.List;

public class LibraryService {
    private static final String DEFAULT_BRANCH_ID = "MAIN";

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final BranchRepository branchRepository;

    private final NotificationService notificationService;
    private final InventoryService inventoryService;
    private final PatronService patronService;
    private final SearchService searchService;
    private final ReservationService reservationService;
    private final LendingService lendingService;
    private final RecommendationService recommendationService;
    private final BranchService branchService;

    public LibraryService() {
        this.bookRepository = new BookRepository();
        this.patronRepository = new PatronRepository();
        this.loanRepository = new LoanRepository();
        this.reservationRepository = new ReservationRepository();
        this.branchRepository = new BranchRepository();

        this.notificationService = new NotificationService();
        this.branchRepository.add(new LibraryBranch(DEFAULT_BRANCH_ID, "Main Branch", "Head Office"));

        this.branchService = new BranchService(branchRepository, bookRepository, loanRepository, reservationRepository);
        this.reservationService = new ReservationService(reservationRepository, bookRepository, patronRepository, notificationService);
        this.inventoryService = new InventoryService(bookRepository, reservationRepository);
        this.patronService = new PatronService(patronRepository, loanRepository);
        this.searchService = new SearchService(bookRepository);
        this.lendingService = new LendingService(bookRepository, patronRepository, loanRepository, reservationService, notificationService);
        this.recommendationService = new RecommendationService(bookRepository, patronRepository, loanRepository);
    }

    public void addBranch(String branchId, String branchName, String address) {
        branchService.addBranch(new LibraryBranch(branchId, branchName, address));
    }

    public List<LibraryBranch> getAllBranches() {
        return branchService.getAllBranches();
    }

    public void addBook(Book book) {
        if (book.getBranchId() == null || book.getBranchId().trim().isEmpty()) {
            book.setBranchId(DEFAULT_BRANCH_ID);
        }
        if (!branchRepository.existsById(book.getBranchId())) {
            throw new InvalidOperationException("Branch " + book.getBranchId() + " does not exist.");
        }
        bookRepository.add(book);
        branchRepository.findById(book.getBranchId()).addBook(book.getIsbn());
    }

    public void removeBook(String isbn) {
        Book book = bookRepository.findByIsbn(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book with ISBN " + isbn + " not found.");
        }
        if (loanRepository.findActiveLoanByBookIsbn(isbn) != null) {
            throw new InvalidOperationException("Cannot remove a book that is currently borrowed.");
        }
        if (reservationRepository.hasActiveReservations(isbn)) {
            throw new InvalidOperationException("Cannot remove a book with active reservations.");
        }
        LibraryBranch branch = branchRepository.findById(book.getBranchId());
        if (branch != null) {
            branch.removeBook(isbn);
        }
        bookRepository.removeByIsbn(isbn);
    }

    public void updateBookDetails(String isbn, String title, String author, int publicationYear) {
        Book book = getBookOrThrow(isbn);
        book.updateDetails(title, author, publicationYear);
        bookRepository.update(book);
    }

    public void registerPatron(Patron patron) {
        patronService.addPatron(patron);
    }

    public void updatePatronInfo(String patronId, String name, String email, String phoneNumber, String address) {
        patronService.updatePatronInfo(patronId, name, email, phoneNumber, address);
    }

    public Loan checkoutBook(String isbn, String patronId) {
        return lendingService.checkoutBook(isbn, patronId);
    }

    public Loan returnBook(String isbn, String patronId) {
        return lendingService.returnBook(isbn, patronId);
    }

    public Reservation reserveBook(String isbn, String patronId) {
        return reservationService.reserveBook(isbn, patronId);
    }

    public List<Book> searchBooks(String query, SearchType type) {
        return searchService.searchBooks(query, type);
    }

    public List<Book> recommendBooks(String patronId) {
        return recommendationService.recommendBooks(patronId);
    }

    public List<Book> getAvailableBooks() {
        return inventoryService.getAvailableBooks();
    }

    public List<Book> getBorrowedBooks() {
        return inventoryService.getBorrowedBooks();
    }

    public List<Loan> getBorrowingHistory(String patronId) {
        return patronService.getBorrowingHistory(patronId);
    }

    public List<Notification> getNotificationsForPatron(String patronId) {
        return notificationService.getNotificationsForPatron(patronId);
    }

    public List<Reservation> getReservationsForBook(String isbn) {
        return reservationService.getReservationsForBook(isbn);
    }

    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        branchService.transferBook(isbn, fromBranchId, toBranchId);
    }

    public List<Book> getBooksAtBranch(String branchId) {
        return branchService.getBooksAtBranch(branchId);
    }

    public void processOverdueLoans() {
        lendingService.processOverdueLoans();
    }

    private Book getBookOrThrow(String isbn) {
        Book book = bookRepository.findByIsbn(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book with ISBN " + isbn + " not found.");
        }
        return book;
    }
}