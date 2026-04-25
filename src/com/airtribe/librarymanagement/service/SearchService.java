package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.enums.SearchType;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.repository.BookRepository;
import com.airtribe.librarymanagement.strategy.AuthorSearchStrategy;
import com.airtribe.librarymanagement.strategy.IsbnSearchStrategy;
import com.airtribe.librarymanagement.strategy.SearchStrategy;
import com.airtribe.librarymanagement.strategy.TitleSearchStrategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SearchService {
    private final BookRepository bookRepository;
    private final Map<SearchType, SearchStrategy> strategies = new EnumMap<>(SearchType.class);

    public SearchService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
        strategies.put(SearchType.TITLE, new TitleSearchStrategy());
        strategies.put(SearchType.AUTHOR, new AuthorSearchStrategy());
        strategies.put(SearchType.ISBN, new IsbnSearchStrategy());
    }

    public List<Book> searchBooks(String query, SearchType type) {
        SearchStrategy strategy = strategies.get(type);
        if (strategy == null) {
            return java.util.Collections.emptyList();
        }
        return strategy.search(query, bookRepository.findAll());
    }

    public void registerStrategy(SearchType type, SearchStrategy strategy) {
        strategies.put(type, strategy);
    }
}