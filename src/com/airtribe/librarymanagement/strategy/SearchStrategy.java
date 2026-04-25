package com.airtribe.librarymanagement.strategy;

import com.airtribe.librarymanagement.model.Book;

import java.util.List;

public interface SearchStrategy {
    List<Book> search(String query, List<Book> books);
}