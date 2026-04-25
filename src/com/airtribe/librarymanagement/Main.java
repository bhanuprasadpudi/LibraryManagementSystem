package com.airtribe.librarymanagement;

import com.airtribe.librarymanagement.enums.SearchType;
import com.airtribe.librarymanagement.model.Book;
import com.airtribe.librarymanagement.model.Loan;
import com.airtribe.librarymanagement.model.Notification;
import com.airtribe.librarymanagement.model.Patron;
import com.airtribe.librarymanagement.model.Reservation;
import com.airtribe.librarymanagement.service.LibraryService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        LibraryService library = new LibraryService();

        library.addBranch("WEST", "West Branch", "West Side Road");

        library.addBook(new Book("9780132350884", "Clean Code", "Robert C. Martin", 2008, "MAIN"));
        library.addBook(new Book("9780137081073", "Clean Architecture", "Robert C. Martin", 2017, "MAIN"));
        library.addBook(new Book("9780321356680", "Effective Java", "Joshua Bloch", 2018, "MAIN"));
        library.addBook(new Book("9780201633610", "Design Patterns", "Erich Gamma", 1994, "MAIN"));

        library.registerPatron(new Patron("P001", "Alice", "alice@example.com", "1111111111", "City A"));
        library.registerPatron(new Patron("P002", "Bob", "bob@example.com", "2222222222", "City B"));

        library.updatePatronInfo("P001", "Alice Johnson", "alice.johnson@example.com", "1111111111", "City A");
        library.updateBookDetails("9780201633610", "Design Patterns: Elements of Reusable Object-Oriented Software", "Erich Gamma", 1994);

        System.out.println("=== Search by author 'Martin' ===");
        printBooks(library.searchBooks("Martin", SearchType.AUTHOR));

        System.out.println("\n=== Alice checks out Clean Code ===");
        Loan aliceLoan = library.checkoutBook("9780132350884", "P001");
        System.out.println(aliceLoan);

        System.out.println("\n=== Bob reserves Clean Code ===");
        Reservation bobReservation = library.reserveBook("9780132350884", "P002");
        System.out.println(bobReservation);

        System.out.println("\n=== Alice returns Clean Code ===");
        Loan returnedLoan = library.returnBook("9780132350884", "P001");
        System.out.println(returnedLoan);

        System.out.println("\n=== Notifications for Bob ===");
        printNotifications(library.getNotificationsForPatron("P002"));

        System.out.println("\n=== Bob checks out Clean Code using reservation ===");
        Loan bobLoan = library.checkoutBook("9780132350884", "P002");
        System.out.println(bobLoan);

        System.out.println("\n=== Borrowing history for Alice ===");
        printLoans(library.getBorrowingHistory("P001"));

        System.out.println("\n=== Books at MAIN branch ===");
        printBooks(library.getBooksAtBranch("MAIN"));

        System.out.println("\n=== Transfer Design Patterns to WEST branch ===");
        library.transferBook("9780201633610", "MAIN", "WEST");

        System.out.println("\n=== Books at WEST branch ===");
        printBooks(library.getBooksAtBranch("WEST"));

        System.out.println("\n=== Recommendations for Alice ===");
        printBooks(library.recommendBooks("P001"));

        System.out.println("\n=== Available books ===");
        printBooks(library.getAvailableBooks());

        System.out.println("\n=== Borrowed books ===");
        printBooks(library.getBorrowedBooks());
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Book book : books) {
            System.out.println("  " + book);
        }
    }

    private static void printLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Loan loan : loans) {
            System.out.println("  " + loan);
        }
    }

    private static void printNotifications(List<Notification> notifications) {
        if (notifications.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Notification notification : notifications) {
            System.out.println("  " + notification);
        }
    }
}