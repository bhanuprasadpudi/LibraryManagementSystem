package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.enums.BookStatus;
import com.airtribe.librarymanagement.exception.BookNotFoundException;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.repository.ReservationRepository;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private final BookRepository bookRepository;
    private final ReservationRepository reservationRepository;

    public InventoryService(BookRepository bookRepository, ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.reservationRepository = reservationRepository;
    }

    public boolean isAvailable(String isbn) {
        Book book = bookRepository.findByIsbn(isbn);
        if (book == null) {
            return false;
        }
        return book.getStatus() == BookStatus.AVAILABLE && reservationRepository.getQueueSize(isbn) == 0;
    }

    public void markBorrowed(String isbn) {
        Book book = getBookOrThrow(isbn);
        book.markAsBorrowed();
    }

    public void markAvailable(String isbn) {
        Book book = getBookOrThrow(isbn);
        book.markAsAvailable();
    }

    public void markReserved(String isbn) {
        Book book = getBookOrThrow(isbn);
        book.markAsReserved();
    }

    public List<Book> getAvailableBooks() {
        List<Book> result = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (isAvailable(book.getIsbn())) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> getBorrowedBooks() {
        List<Book> result = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (book.getStatus() == BookStatus.BORROWED) {
                result.add(book);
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
}