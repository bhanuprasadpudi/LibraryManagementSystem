# Library Management System

A Java-based Library Management System designed using OOP principles, SOLID design principles, Strategy pattern, and Observer pattern.

## Features
- Book management
- Patron management
- Search by title, author, and ISBN
- Checkout and return flow
- Inventory tracking
- Reservation system
- Notifications for reserved books
- Recommendations based on borrowing history
- Multi-branch support

## Package Structure
- `com.airtribe.librarymanagement.model`
- `com.airtribe.librarymanagement.repository`
- `com.airtribe.librarymanagement.service`
- `com.airtribe.librarymanagement.strategy`
- `com.airtribe.librarymanagement.observer`
- `com.airtribe.librarymanagement.enums`
- `com.airtribe.librarymanagement.exception`
- `com.airtribe.librarymanagement.util`


## Class Diagram

```mermaid

class Book {
  +String isbn
  +String title
  +String author
  +int publicationYear
  +BookStatus status
  +String branchId
}

class Patron {
  +String patronId
  +String name
  +String email
  +String phoneNumber
  +String address
}

class Loan {
  +String loanId
  +String isbn
  +String patronId
  +LocalDate checkoutDate
  +LocalDate dueDate
  +LocalDate returnDate
  +LoanStatus status
}

class Reservation {
  +String reservationId
  +String isbn
  +String patronId
  +LocalDate reservationDate
  +ReservationStatus status
  +int queuePosition
}

class LibraryBranch {
  +String branchId
  +String branchName
  +String address
}

class Notification {
  +String notificationId
  +String patronId
  +String message
  +NotificationType type
  +LocalDateTime createdAt
  +boolean read
}

class BookRepository
class PatronRepository
class LoanRepository
class ReservationRepository
class BranchRepository

class LibraryService
class InventoryService
class PatronService
class LendingService
class SearchService
class ReservationService
class NotificationService
class RecommendationService
class BranchService

class SearchStrategy
<<interface>> SearchStrategy
class TitleSearchStrategy
class AuthorSearchStrategy
class IsbnSearchStrategy

class RecommendationStrategy
<<interface>> RecommendationStrategy
class BorrowHistoryRecommendationStrategy

class AvailabilitySubject
<<interface>> AvailabilitySubject
class AvailabilityObserver
<<interface>> AvailabilityObserver
class PatronNotificationObserver

BookRepository "1" o-- "*" Book
PatronRepository "1" o-- "*" Patron
LoanRepository "1" o-- "*" Loan
ReservationRepository "1" o-- "*" Reservation
BranchRepository "1" o-- "*" LibraryBranch

LibraryService --> BookRepository
LibraryService --> PatronRepository
LibraryService --> LoanRepository
LibraryService --> ReservationRepository
LibraryService --> BranchRepository

LibraryService --> InventoryService
LibraryService --> PatronService
LibraryService --> LendingService
LibraryService --> SearchService
LibraryService --> ReservationService
LibraryService --> NotificationService
LibraryService --> RecommendationService
LibraryService --> BranchService

SearchService --> SearchStrategy
SearchStrategy <|.. TitleSearchStrategy
SearchStrategy <|.. AuthorSearchStrategy
SearchStrategy <|.. IsbnSearchStrategy

RecommendationService --> RecommendationStrategy
RecommendationStrategy <|.. BorrowHistoryRecommendationStrategy

AvailabilitySubject <|.. ReservationService
AvailabilityObserver <|.. PatronNotificationObserver
PatronNotificationObserver --> NotificationService

LendingService --> ReservationService
LendingService --> NotificationService
ReservationService --> NotificationService
BranchService --> BranchRepository
BranchService --> BookRepository