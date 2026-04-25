package com.airtribe.librarymanagement.model;

import com.airtribe.librarymanagement.enums.BookStatus;

import java.util.Objects;

public class Book {
    private final String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private BookStatus status;
    private String branchId;

    public Book(String isbn, String title, String author, int publicationYear) {
        this(isbn, title, author, publicationYear, null);
    }

    public Book(String isbn, String title, String author, int publicationYear, String branchId) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.branchId = branchId;
        this.status = BookStatus.AVAILABLE;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public BookStatus getStatus() {
        return status;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }

    public void updateDetails(String title, String author, int publicationYear) {
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
    }

    public void markAsAvailable() {
        this.status = BookStatus.AVAILABLE;
    }

    public void markAsBorrowed() {
        this.status = BookStatus.BORROWED;
    }

    public void markAsReserved() {
        this.status = BookStatus.RESERVED;
    }

    public void markAsLost() {
        this.status = BookStatus.LOST;
    }

    public void markAsDamaged() {
        this.status = BookStatus.DAMAGED;
    }

    public boolean isAvailable() {
        return status == BookStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return "Book{" +
                "isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", publicationYear=" + publicationYear +
                ", status=" + status +
                ", branchId='" + branchId + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }
}