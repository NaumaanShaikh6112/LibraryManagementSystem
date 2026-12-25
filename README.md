# Library Management System

A Core Java low-level design project for managing books, patrons, lending, reservations, multiple branches, and book recommendations without external dependencies.

## Features

Core features:
- Book catalog management with add, update, remove, and copy availability tracking
- Patron registration, profile updates, and borrowing history tracking
- Lending workflow for book checkout and return with loan records
- Strategy-based search by title, author, or ISBN
- Built-in logging using java.util.logging.Logger

Extended features:
- Reservation queue for unavailable books with automatic observer notifications when returned
- Multi-branch support with per-branch copy counts and inter-branch book transfers
- Recommendation engine suggesting unread available books based on preferred genres and borrowing history

## Class Diagram

```mermaid
classDiagram
    class Book {
        -String isbn
        -String title
        -String author
        -int publicationYear
        -String genre
        -int totalCopies
        -int availableCopies
        -BookStatus status
        +isAvailable() boolean
        +decrementAvailableCopy() void
        +incrementAvailableCopy() void
    }

    class BookStatus {
        <<enumeration>>
        AVAILABLE
        BORROWED
        RESERVED
    }

    class Branch {
        -String branchId
        -String name
        -String location
        -Map~String, Integer~ branchInventory
        +addBookCopy(isbn, count) void
        +removeBookCopy(isbn, count) boolean
    }

    class Patron {
        -String id
        -String name
        -String email
        -Set~String~ preferredGenres
        -List~LoanRecord~ borrowingHistory
    }

    class LoanRecord {
        -String loanId
        -String bookIsbn
        -String patronId
        -String branchId
        -LocalDate checkoutDate
        -LocalDate returnDate
        -boolean returned
    }

    class Reservation {
        -String reservationId
        -String bookIsbn
        -String patronId
        -LocalDateTime timestamp
        -boolean active
    }

    class SearchStrategy {
        <<interface>>
        +search(books, query) List~Book~
    }

    class TitleSearchStrategy
    class AuthorSearchStrategy
    class IsbnSearchStrategy

    class BookAvailabilityObserver {
        <<interface>>
        +onBookAvailable(book, patron) void
    }

    class NotificationService

    class EntityFactory {
        +createBook(...) Book
        +createPatron(...) Patron
        +createBranch(...) Branch
        +createLoanRecord(...) LoanRecord
        +createReservation(...) Reservation
    }

    class InventoryService
    class PatronService
    class BranchService
    class LendingService
    class RecommendationService

    Book --> BookStatus
    Patron --> LoanRecord
    SearchStrategy <|.. TitleSearchStrategy
    SearchStrategy <|.. AuthorSearchStrategy
    SearchStrategy <|.. IsbnSearchStrategy
    BookAvailabilityObserver <|.. NotificationService
    InventoryService --> Book
    InventoryService ..> SearchStrategy
    PatronService --> Patron
    BranchService --> Branch
    BranchService --> InventoryService
    LendingService --> InventoryService
    LendingService --> PatronService
    LendingService --> BranchService
    LendingService --> LoanRecord
    LendingService --> Reservation
    LendingService --> BookAvailabilityObserver
    RecommendationService --> InventoryService
    RecommendationService --> PatronService
```

## OOP, SOLID, and Design Patterns

OOP concepts:
- Encapsulation: private fields with controlled getters, setters, and domain methods in model classes
- Abstraction: SearchStrategy and BookAvailabilityObserver interfaces hide implementation details from services
- Polymorphism: different search strategies and observers are handled uniformly through their interfaces

SOLID principles:
- Single Responsibility: models hold data, services handle business workflows, EntityFactory handles validated creation, and LoggerUtil configures logging
- Open/Closed: new search strategies or availability observers can be added without modifying InventoryService or LendingService
- Dependency Inversion: services depend on SearchStrategy and BookAvailabilityObserver abstractions rather than concrete implementations

Design patterns:
- Strategy Pattern: SearchStrategy with TitleSearchStrategy, AuthorSearchStrategy, and IsbnSearchStrategy
- Observer Pattern: BookAvailabilityObserver with NotificationService notifying patrons when reserved books are returned
- Factory Pattern: EntityFactory centralizes input validation and ID generation for books, patrons, branches, loans, and reservations

## Compile and Run

Compile all Java source files from the project root:

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
javac -d out $files
```

Run the manual test suite:

```powershell
java -cp out com.airtribe.library.test.TestRunner
```

Run the end-to-end demo:

```powershell
java -cp out com.airtribe.library.Main
```

## Sample Output

TestRunner summary:

```text
[PASS] Recommendation count excludes read and mismatched genres
[PASS] Recommends unread Sci-Fi book
[PASS] BookNotFoundException thrown
[PASS] PatronNotFoundException thrown
[PASS] BookUnavailableException thrown when no copies left

=== Test Summary ===
Passed: 25
Failed: 0
```

Main demo snippet:

```text
--- Search Results ---
Title 'Clean': [Book[isbn=978-0132350884, title='Clean Code', author='Robert C. Martin', year=2008, genre='Software', available=1/1, status=AVAILABLE]]
Author 'Bloch': [Book[isbn=978-0134685991, title='Effective Java', author='Joshua Bloch', year=2018, genre='Software', available=2/2, status=AVAILABLE]]
ISBN '978-0441172719': [Book[isbn=978-0441172719, title='Dune', author='Frank Herbert', year=1965, genre='Sci-Fi', available=2/2, status=AVAILABLE]]

--- Lending & Reservation ---
[INFO] com.airtribe.library.service.LendingService - Checked out 'Clean Code' to Alice from Central Library (Loan ID: LN-1001)
[INFO] com.airtribe.library.service.LendingService - Reserved 'Clean Code' for Bob (Reservation ID: RS-5001)
[INFO] com.airtribe.library.service.LendingService - Returned 'Clean Code' (Loan ID: LN-1001) to Central Library
[INFO] com.airtribe.library.interfaces.NotificationService - Notification to Bob (bob@example.com): 'Clean Code' (ISBN 978-0132350884) is now available for pickup.
Notifications sent: 1

--- Branch Transfer ---
[INFO] com.airtribe.library.service.BranchService - Transferred 1 copy(ies) of ISBN 978-0441172719 from Central Library to Westside Branch
Central Dune copies: 1
Westside Dune copies: 1

--- Recommendations for Alice ---
[INFO] com.airtribe.library.service.RecommendationService - Generated 1 recommendation(s) for patron Alice
Recommended: Effective Java (Software)
```
