package com.airtribe.librarymanagement.repository;

import com.airtribe.librarymanagement.model.Loan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoanRepository {
    private final Map<String, Loan> loansById = new HashMap<>();
    private final Map<String, List<Loan>> loansByPatronId = new HashMap<>();

    public void add(Loan loan) {
        loansById.put(loan.getLoanId(), loan);
        loansByPatronId.computeIfAbsent(loan.getPatronId(), key -> new ArrayList<>()).add(loan);
    }

    public void update(Loan loan) {
        loansById.put(loan.getLoanId(), loan);
        List<Loan> patronLoans = loansByPatronId.computeIfAbsent(loan.getPatronId(), key -> new ArrayList<>());
        boolean replaced = false;
        for (int i = 0; i < patronLoans.size(); i++) {
            if (patronLoans.get(i).getLoanId().equals(loan.getLoanId())) {
                patronLoans.set(i, loan);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            patronLoans.add(loan);
        }
    }

    public Loan findById(String loanId) {
        return loansById.get(loanId);
    }

    public List<Loan> findByPatronId(String patronId) {
        return new ArrayList<>(loansByPatronId.getOrDefault(patronId, new ArrayList<>()));
    }

    public Loan findActiveLoanByBookIsbn(String isbn) {
        for (Loan loan : loansById.values()) {
            if (loan.getIsbn().equals(isbn) && loan.isActive()) {
                return loan;
            }
        }
        return null;
    }

    public List<Loan> findAll() {
        return new ArrayList<>(loansById.values());
    }
}