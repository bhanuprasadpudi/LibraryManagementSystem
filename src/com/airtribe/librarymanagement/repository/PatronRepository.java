package com.airtribe.librarymanagement.repository;

import com.airtribe.librarymanagement.exception.DuplicatePatronException;
import com.airtribe.librarymanagement.exception.PatronNotFoundException;
import com.airtribe.librarymanagement.model.Patron;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PatronRepository {
    private final Map<String, Patron> patronsById = new HashMap<>();

    public void add(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron cannot be null");
        }
        if (patronsById.containsKey(patron.getPatronId())) {
            throw new DuplicatePatronException("Patron with ID " + patron.getPatronId() + " already exists.");
        }
        patronsById.put(patron.getPatronId(), patron);
    }

    public void update(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron cannot be null");
        }
        if (!patronsById.containsKey(patron.getPatronId())) {
            throw new PatronNotFoundException("Patron with ID " + patron.getPatronId() + " not found.");
        }
        patronsById.put(patron.getPatronId(), patron);
    }

    public Patron removeById(String patronId) {
        return patronsById.remove(patronId);
    }

    public Patron findById(String patronId) {
        return patronsById.get(patronId);
    }

    public boolean existsById(String patronId) {
        return patronsById.containsKey(patronId);
    }

    public List<Patron> findAll() {
        return new ArrayList<>(patronsById.values());
    }
}