package com.airtribe.librarymanagement.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class LibraryBranch {
    private final String branchId;
    private String branchName;
    private String address;
    private final Set<String> bookIsbns;

    public LibraryBranch(String branchId, String branchName, String address) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.address = address;
        this.bookIsbns = new LinkedHashSet<>();
    }

    public String getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public String getAddress() {
        return address;
    }

    public Set<String> getBookIsbns() {
        return Collections.unmodifiableSet(bookIsbns);
    }

    public void addBook(String isbn) {
        bookIsbns.add(isbn);
    }

    public void removeBook(String isbn) {
        bookIsbns.remove(isbn);
    }

    public boolean hasBook(String isbn) {
        return bookIsbns.contains(isbn);
    }

    @Override
    public String toString() {
        return "LibraryBranch{" +
                "branchId='" + branchId + '\'' +
                ", branchName='" + branchName + '\'' +
                ", address='" + address + '\'' +
                ", booksCount=" + bookIsbns.size() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LibraryBranch)) return false;
        LibraryBranch that = (LibraryBranch) o;
        return Objects.equals(branchId, that.branchId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branchId);
    }
}