package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.exception.PatronNotFoundException;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.Loan;
import com.airtribe.librarymanagement.model.Patron;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.repository.LoanRepository;
import com.airtribe.librarymanagement.repository.PatronRepository;
import com.airtribe.librarymanagement.strategy.BorrowHistoryRecommendationStrategy;
import com.airtribe.librarymanagement.strategy.RecommendationStrategy;

import java.util.List;

public class RecommendationService {
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private final RecommendationStrategy recommendationStrategy;

    public RecommendationService(BookRepository bookRepository,
                                 PatronRepository patronRepository,
                                 LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
        this.recommendationStrategy = new BorrowHistoryRecommendationStrategy();
    }

    public List<Book> recommendBooks(String patronId) {
        Patron patron = patronRepository.findById(patronId);
        if (patron == null) {
            throw new PatronNotFoundException("Patron with ID " + patronId + " not found.");
        }
        return recommendationStrategy.recommend(patron, bookRepository.findAll(), loanRepository.findAll());
    }
}