package com.airtribe.librarymanagement.repository;

import com.airtribe.librarymanagement.enums.BookStatus;
import com.airtribe.librarymanagement.exception.BookNotFoundException;
import com.airtribe.librarymanagement.exception.DuplicateBookException;
import com.airtribe.librarymanagement.model.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookRepository {
    private final Map<String, Book> booksByIsbn = new HashMap<>();

    public void add(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        if (booksByIsbn.containsKey(book.getIsbn())) {
            throw new DuplicateBookException("Book with ISBN " + book.getIsbn() + " already exists.");
        }
        booksByIsbn.put(book.getIsbn(), book);
    }

    public void update(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        if (!booksByIsbn.containsKey(book.getIsbn())) {
            throw new BookNotFoundException("Book with ISBN " + book.getIsbn() + " not found.");
        }
        booksByIsbn.put(book.getIsbn(), book);
    }

    public Book removeByIsbn(String isbn) {
        return booksByIsbn.remove(isbn);
    }

    public Book findByIsbn(String isbn) {
        return booksByIsbn.get(isbn);
    }

    public boolean existsByIsbn(String isbn) {
        return booksByIsbn.containsKey(isbn);
    }

    public List<Book> findAll() {
        return new ArrayList<>(booksByIsbn.values());
    }

    public List<Book> findByStatus(BookStatus status) {
        List<Book> result = new ArrayList<>();
        for (Book book : booksByIsbn.values()) {
            if (book.getStatus() == status) {
                result.add(book);
            }
        }
        return result;
    }
}