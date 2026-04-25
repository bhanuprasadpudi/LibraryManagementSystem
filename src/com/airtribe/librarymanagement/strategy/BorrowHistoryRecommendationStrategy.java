package com.airtribe.librarymanagement.strategy;

import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.Loan;
import com.airtribe.librarymanagement.model.Patron;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BorrowHistoryRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, List<Loan> allLoans) {
        Set<String> borrowedIsbns = new HashSet<>();
        Map<String, Integer> authorFrequency = new HashMap<>();

        for (Loan loan : allLoans) {
            if (patron.getBorrowingHistoryLoanIds().contains(loan.getLoanId())) {
                borrowedIsbns.add(loan.getIsbn());
                for (Book book : allBooks) {
                    if (book.getIsbn().equals(loan.getIsbn())) {
                        authorFrequency.put(book.getAuthor(), authorFrequency.getOrDefault(book.getAuthor(), 0) + 1);
                        break;
                    }
                }
            }
        }

        Set<String> favoriteAuthors = authorFrequency.keySet();
        List<Book> candidates = new ArrayList<>();

        for (Book book : allBooks) {
            if (!book.isAvailable()) {
                continue;
            }
            if (borrowedIsbns.contains(book.getIsbn())) {
                continue;
            }
            candidates.add(book);
        }

        candidates.sort(new Comparator<Book>() {
            @Override
            public int compare(Book a, Book b) {
                int scoreA = favoriteAuthors.contains(a.getAuthor()) ? 1 : 0;
                int scoreB = favoriteAuthors.contains(b.getAuthor()) ? 1 : 0;
                if (scoreA != scoreB) {
                    return Integer.compare(scoreB, scoreA);
                }
                return a.getTitle().compareToIgnoreCase(b.getTitle());
            }
        });

        if (candidates.size() > 5) {
            return new ArrayList<>(candidates.subList(0, 5));
        }
        return candidates;
    }
}