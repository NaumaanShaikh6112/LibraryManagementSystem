package com.airtribe.library;

import com.airtribe.library.exception.BookNotFoundException;
import com.airtribe.library.interfaces.AuthorSearchStrategy;
import com.airtribe.library.interfaces.EntityFactory;
import com.airtribe.library.interfaces.IsbnSearchStrategy;
import com.airtribe.library.interfaces.NotificationService;
import com.airtribe.library.interfaces.TitleSearchStrategy;
import com.airtribe.library.model.Book;
import com.airtribe.library.model.Branch;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.service.BranchService;
import com.airtribe.library.service.InventoryService;
import com.airtribe.library.service.LendingService;
import com.airtribe.library.service.PatronService;
import com.airtribe.library.service.RecommendationService;
import java.util.List;
import java.util.Set;

/**
 * End-to-end demonstration of the Library Management System.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Library Management System Demo ===");

        InventoryService inventoryService = new InventoryService();
        PatronService patronService = new PatronService();
        BranchService branchService = new BranchService(inventoryService);
        LendingService lendingService = new LendingService(inventoryService, patronService, branchService);
        RecommendationService recommendationService = new RecommendationService(inventoryService, patronService);
        NotificationService notificationService = new NotificationService();
        lendingService.addObserver(notificationService);

        // 1. Setup branches
        Branch central = EntityFactory.createBranch("BR-1", "Central Library", "Downtown");
        Branch west = EntityFactory.createBranch("BR-2", "Westside Branch", "West End");
        branchService.addBranch(central);
        branchService.addBranch(west);

        // 2. Add books and assign to branches
        Book cleanCode = EntityFactory.createBook("978-0132350884", "Clean Code", "Robert C. Martin", 2008, "Software", 1);
        Book effectiveJava = EntityFactory.createBook("978-0134685991", "Effective Java", "Joshua Bloch", 2018, "Software", 2);
        Book dune = EntityFactory.createBook("978-0441172719", "Dune", "Frank Herbert", 1965, "Sci-Fi", 2);

        inventoryService.addBook(cleanCode);
        inventoryService.addBook(effectiveJava);
        inventoryService.addBook(dune);

        branchService.assignBookToBranch("BR-1", cleanCode.getIsbn(), 1);
        branchService.assignBookToBranch("BR-1", effectiveJava.getIsbn(), 2);
        branchService.assignBookToBranch("BR-1", dune.getIsbn(), 2);

        // 3. Register patrons
        Patron alice = EntityFactory.createPatron("P-101", "Alice", "alice@example.com", Set.of("Software"));
        Patron bob = EntityFactory.createPatron("P-102", "Bob", "bob@example.com", Set.of("Software", "Sci-Fi"));
        patronService.addPatron(alice);
        patronService.addPatron(bob);

        // 4. Search strategies
        System.out.println("\n--- Search Results ---");
        System.out.println("Title 'Clean': " + inventoryService.searchBooks(new TitleSearchStrategy(), "Clean"));
        System.out.println("Author 'Bloch': " + inventoryService.searchBooks(new AuthorSearchStrategy(), "Bloch"));
        System.out.println("ISBN '978-0441172719': " + inventoryService.searchBooks(new IsbnSearchStrategy(), "978-0441172719"));

        // 5. Checkout, Reserve, Return, and Observer Notification
        System.out.println("\n--- Lending & Reservation ---");
        LoanRecord aliceLoan = lendingService.checkoutBook(cleanCode.getIsbn(), alice.getId(), central.getBranchId());
        lendingService.reserveBook(cleanCode.getIsbn(), bob.getId());
        lendingService.returnBook(aliceLoan.getLoanId());
        System.out.println("Notifications sent: " + notificationService.getSentNotifications().size());

        // 6. Branch transfer
        System.out.println("\n--- Branch Transfer ---");
        branchService.transferBook("BR-1", "BR-2", dune.getIsbn(), 1);
        System.out.println("Central Dune copies: " + central.getCopyCount(dune.getIsbn()));
        System.out.println("Westside Dune copies: " + west.getCopyCount(dune.getIsbn()));

        // 7. Recommendations
        System.out.println("\n--- Recommendations for Alice ---");
        List<Book> recs = recommendationService.recommendBooks(alice.getId(), 5);
        for (Book rec : recs) {
            System.out.println("Recommended: " + rec.getTitle() + " (" + rec.getGenre() + ")");
        }

        // 8. Exception handling demo
        System.out.println("\n--- Exception Handling ---");
        try {
            inventoryService.getBookByIsbn("000-0000000000");
        } catch (BookNotFoundException ex) {
            System.out.println("Caught expected exception: " + ex.getMessage());
        }

        System.out.println("\n=== Demo Completed ===");
    }
}
