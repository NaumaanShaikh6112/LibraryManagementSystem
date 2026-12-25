package com.airtribe.library.test;

import com.airtribe.library.exception.BookNotFoundException;
import com.airtribe.library.exception.BookUnavailableException;
import com.airtribe.library.exception.PatronNotFoundException;
import com.airtribe.library.interfaces.AuthorSearchStrategy;
import com.airtribe.library.interfaces.EntityFactory;
import com.airtribe.library.interfaces.IsbnSearchStrategy;
import com.airtribe.library.interfaces.NotificationService;
import com.airtribe.library.interfaces.TitleSearchStrategy;
import com.airtribe.library.model.Book;
import com.airtribe.library.model.BookStatus;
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
 * Manual test suite verifying all core and extended features of the Library Management System.
 */
public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== Running Library Management System Tests ===");

        testBookAndPatronCrud();
        testSearchStrategies();
        testCheckoutReturnAndInventoryCounts();
        testReservationAndObserverNotification();
        testBranchTransfer();
        testRecommendations();
        testExceptions();

        System.out.println("\n=== Test Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testBookAndPatronCrud() {
        InventoryService inventory = new InventoryService();
        PatronService patrons = new PatronService();

        Book b1 = EntityFactory.createBook("ISBN-1", "Java Basics", "Author A", 2020, "Tech", 2);
        inventory.addBook(b1);
        assertEquals("Java Basics", inventory.getBookByIsbn("ISBN-1").getTitle(), "Add & fetch book");

        inventory.updateBook("ISBN-1", "Java Advanced", "Author A", 2021, "Tech", 3);
        assertEquals("Java Advanced", inventory.getBookByIsbn("ISBN-1").getTitle(), "Update book title");
        assertEquals(3, inventory.getBookByIsbn("ISBN-1").getTotalCopies(), "Update book copies");

        Patron p1 = EntityFactory.createPatron("P1", "Alice", "alice@test.com", Set.of("Tech"));
        patrons.addPatron(p1);
        patrons.updatePatron("P1", "Alice Smith", "alice2@test.com", Set.of("Sci-Fi"));
        assertEquals("Alice Smith", patrons.getPatronById("P1").getName(), "Update patron name");
        assertTrue(patrons.getPatronById("P1").getPreferredGenres().contains("Sci-Fi"), "Update patron genres");

        inventory.removeBook("ISBN-1");
        assertEquals(0, inventory.getAllBooks().size(), "Remove book from catalog");
    }

    private static void testSearchStrategies() {
        InventoryService inventory = new InventoryService();
        inventory.addBook(EntityFactory.createBook("ISBN-10", "Effective Java", "Joshua Bloch", 2018, "Tech", 1));
        inventory.addBook(EntityFactory.createBook("ISBN-20", "Clean Code", "Robert Martin", 2008, "Tech", 1));

        assertEquals(1, inventory.searchBooks(new TitleSearchStrategy(), "effective").size(), "Title search");
        assertEquals(1, inventory.searchBooks(new AuthorSearchStrategy(), "martin").size(), "Author search");
        assertEquals(1, inventory.searchBooks(new IsbnSearchStrategy(), "ISBN-10").size(), "ISBN search");
    }

    private static void testCheckoutReturnAndInventoryCounts() {
        InventoryService inventory = new InventoryService();
        PatronService patrons = new PatronService();
        BranchService branches = new BranchService(inventory);
        LendingService lending = new LendingService(inventory, patrons, branches);

        Branch br = EntityFactory.createBranch("B1", "Main", "Center");
        branches.addBranch(br);

        Book b = EntityFactory.createBook("ISBN-100", "Design Patterns", "GoF", 1994, "Tech", 2);
        inventory.addBook(b);
        branches.assignBookToBranch("B1", "ISBN-100", 2);

        Patron p = EntityFactory.createPatron("P1", "Bob", "bob@test.com", Set.of("Tech"));
        patrons.addPatron(p);

        LoanRecord loan = lending.checkoutBook("ISBN-100", "P1", "B1");
        assertEquals(1, inventory.getTotalAvailableCopies(), "Available copies after checkout");
        assertEquals(1, inventory.getTotalBorrowedCopies(), "Borrowed copies after checkout");
        assertEquals(1, br.getCopyCount("ISBN-100"), "Branch copies after checkout");

        lending.returnBook(loan.getLoanId());
        assertEquals(2, inventory.getTotalAvailableCopies(), "Available copies after return");
        assertEquals(0, inventory.getTotalBorrowedCopies(), "Borrowed copies after return");
        assertTrue(loan.isReturned(), "Loan marked returned");
    }

    private static void testReservationAndObserverNotification() {
        InventoryService inventory = new InventoryService();
        PatronService patrons = new PatronService();
        BranchService branches = new BranchService(inventory);
        LendingService lending = new LendingService(inventory, patrons, branches);
        NotificationService notifier = new NotificationService();
        lending.addObserver(notifier);

        branches.addBranch(EntityFactory.createBranch("B1", "Main", "Center"));
        inventory.addBook(EntityFactory.createBook("ISBN-200", "Refactoring", "Martin Fowler", 2018, "Tech", 1));
        branches.assignBookToBranch("B1", "ISBN-200", 1);

        patrons.addPatron(EntityFactory.createPatron("P1", "Alice", "a@test.com", Set.of()));
        patrons.addPatron(EntityFactory.createPatron("P2", "Bob", "b@test.com", Set.of()));

        LoanRecord loan = lending.checkoutBook("ISBN-200", "P1", "B1");
        lending.reserveBook("ISBN-200", "P2");
        assertEquals(BookStatus.RESERVED, inventory.getBookByIsbn("ISBN-200").getStatus(), "Book status RESERVED");

        lending.returnBook(loan.getLoanId());
        assertEquals(1, notifier.getSentNotifications().size(), "Observer notified on return");
        assertTrue(notifier.getSentNotifications().get(0).contains("Bob"), "Notification addressed to Bob");
    }

    private static void testBranchTransfer() {
        InventoryService inventory = new InventoryService();
        BranchService branches = new BranchService(inventory);

        Branch b1 = EntityFactory.createBranch("B1", "Central", "Downtown");
        Branch b2 = EntityFactory.createBranch("B2", "North", "Uptown");
        branches.addBranch(b1);
        branches.addBranch(b2);

        inventory.addBook(EntityFactory.createBook("ISBN-300", "Dune", "Frank Herbert", 1965, "Sci-Fi", 3));
        branches.assignBookToBranch("B1", "ISBN-300", 3);

        branches.transferBook("B1", "B2", "ISBN-300", 2);
        assertEquals(1, b1.getCopyCount("ISBN-300"), "Source branch copy count after transfer");
        assertEquals(2, b2.getCopyCount("ISBN-300"), "Destination branch copy count after transfer");
    }

    private static void testRecommendations() {
        InventoryService inventory = new InventoryService();
        PatronService patrons = new PatronService();
        BranchService branches = new BranchService(inventory);
        LendingService lending = new LendingService(inventory, patrons, branches);
        RecommendationService recs = new RecommendationService(inventory, patrons);

        branches.addBranch(EntityFactory.createBranch("B1", "Central", "Downtown"));
        inventory.addBook(EntityFactory.createBook("ISBN-1", "Dune", "Frank Herbert", 1965, "Sci-Fi", 1));
        inventory.addBook(EntityFactory.createBook("ISBN-2", "Foundation", "Isaac Asimov", 1951, "Sci-Fi", 1));
        inventory.addBook(EntityFactory.createBook("ISBN-3", "Clean Code", "Robert Martin", 2008, "Tech", 1));
        branches.assignBookToBranch("B1", "ISBN-1", 1);

        patrons.addPatron(EntityFactory.createPatron("P1", "Alice", "a@test.com", Set.of("Sci-Fi")));
        lending.checkoutBook("ISBN-1", "P1", "B1");

        List<Book> recommended = recs.recommendBooks("P1", 5);
        assertEquals(1, recommended.size(), "Recommendation count excludes read and mismatched genres");
        assertEquals("ISBN-2", recommended.get(0).getIsbn(), "Recommends unread Sci-Fi book");
    }

    private static void testExceptions() {
        InventoryService inventory = new InventoryService();
        PatronService patrons = new PatronService();
        BranchService branches = new BranchService(inventory);
        LendingService lending = new LendingService(inventory, patrons, branches);

        assertThrows(BookNotFoundException.class, () -> inventory.getBookByIsbn("MISSING"), "BookNotFoundException thrown");
        assertThrows(PatronNotFoundException.class, () -> patrons.getPatronById("MISSING"), "PatronNotFoundException thrown");

        branches.addBranch(EntityFactory.createBranch("B1", "Main", "Center"));
        inventory.addBook(EntityFactory.createBook("ISBN-9", "Limited Book", "Author", 2022, "Fiction", 1));
        branches.assignBookToBranch("B1", "ISBN-9", 1);
        patrons.addPatron(EntityFactory.createPatron("P1", "Alice", "a@test.com", Set.of()));
        patrons.addPatron(EntityFactory.createPatron("P2", "Bob", "b@test.com", Set.of()));

        lending.checkoutBook("ISBN-9", "P1", "B1");
        assertThrows(BookUnavailableException.class,
                () -> lending.checkoutBook("ISBN-9", "P2", "B1"),
                "BookUnavailableException thrown when no copies left");
    }

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }

    private static void assertEquals(Object expected, Object actual, String testName) {
        if (expected == null ? actual == null : expected.equals(actual)) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String testName) {
        try {
            action.run();
            failed++;
            System.out.println("[FAIL] " + testName + " (no exception thrown)");
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                passed++;
                System.out.println("[PASS] " + testName);
            } else {
                failed++;
                System.out.println("[FAIL] " + testName + " (unexpected " + ex.getClass().getSimpleName() + ")");
            }
        }
    }
}
