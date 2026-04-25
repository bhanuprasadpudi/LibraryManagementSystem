package com.airtribe.librarymanagement.strategy;

import com.airtribe.librarymanagement.model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AuthorSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(String query, List<Book> books) {
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getAuthor() != null && book.getAuthor().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(book);
            }
        }
        return result;
    }
}