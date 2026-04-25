package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.exception.PatronNotFoundException;
import com.airtribe.librarymanagement.model.Loan;
import com.airtribe.librarymanagement.model.Patron;
import com.airtribe.librarymanagement.repository.LoanRepository;
import com.airtribe.librarymanagement.repository.PatronRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PatronService {
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;

    public PatronService(PatronRepository patronRepository, LoanRepository loanRepository) {
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
    }

    public void addPatron(Patron patron) {
        patronRepository.add(patron);
    }

    public void updatePatronInfo(String patronId, String name, String email, String phoneNumber, String address) {
        Patron patron = getPatronById(patronId);
        patron.updateContactInfo(name, email, phoneNumber, address);
        patronRepository.update(patron);
    }

    public void removePatron(String patronId) {
        patronRepository.removeById(patronId);
    }

    public Patron getPatronById(String patronId) {
        Patron patron = patronRepository.findById(patronId);
        if (patron == null) {
            throw new PatronNotFoundException("Patron with ID " + patronId + " not found.");
        }
        return patron;
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }

    public List<Loan> getBorrowingHistory(String patronId) {
        getPatronById(patronId);
        List<Loan> loans = loanRepository.findByPatronId(patronId);
        loans.sort(Comparator.comparing(Loan::getCheckoutDate).reversed());
        return new ArrayList<>(loans);
    }
}