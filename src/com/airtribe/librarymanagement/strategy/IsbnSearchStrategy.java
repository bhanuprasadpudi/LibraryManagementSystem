package com.airtribe.librarymanagement.strategy;

import com.airtribe.librarymanagement.model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class IsbnSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(String query, List<Book> books) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getIsbn() != null && book.getIsbn().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(book);
            }
        }
        return result;
    }
}