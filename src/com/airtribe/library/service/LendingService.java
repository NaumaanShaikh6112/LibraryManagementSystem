package com.airtribe.library.service;

import com.airtribe.library.exception.BookUnavailableException;
import com.airtribe.library.interfaces.BookAvailabilityObserver;
import com.airtribe.library.interfaces.EntityFactory;
import com.airtribe.library.model.Book;
import com.airtribe.library.model.BookStatus;
import com.airtribe.library.model.Branch;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.model.Reservation;
import com.airtribe.library.util.LoggerUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.logging.Logger;

/**
 * Handles book checkout, return, reservations, and observer notifications.
 */
public class LendingService {
    private static final Logger LOGGER = LoggerUtil.getLogger(LendingService.class);

    private final InventoryService inventoryService;
    private final PatronService patronService;
    private final BranchService branchService;
    private final Map<String, LoanRecord> loansById = new HashMap<>();
    private final Map<String, Queue<Reservation>> reservationQueues = new HashMap<>();
    private final List<BookAvailabilityObserver> observers = new ArrayList<>();

    public LendingService(InventoryService inventoryService, PatronService patronService, BranchService branchService) {
        this.inventoryService = inventoryService;
        this.patronService = patronService;
        this.branchService = branchService;
    }

    public void addObserver(BookAvailabilityObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public LoanRecord checkoutBook(String isbn, String patronId, String branchId) {
        Book book = inventoryService.getBookByIsbn(isbn);
        Patron patron = patronService.getPatronById(patronId);
        Branch branch = branchService.getBranchById(branchId);

        if (!book.isAvailable() || branch.getCopyCount(isbn) <= 0) {
            LOGGER.warning("Checkout failed. Book unavailable: " + book.getTitle() + " at branch " + branch.getName());
            throw new BookUnavailableException("Book '" + book.getTitle() + "' is unavailable at branch " + branch.getName());
        }

        book.decrementAvailableCopy();
        branch.removeBookCopy(isbn, 1);
        inventoryService.syncAvailabilitySets(book);

        LoanRecord loan = EntityFactory.createLoanRecord(isbn, patronId, branchId);
        loansById.put(loan.getLoanId(), loan);
        patronService.recordLoan(patronId, loan);

        LOGGER.info("Checked out '" + book.getTitle() + "' to " + patron.getName()
                + " from " + branch.getName() + " (Loan ID: " + loan.getLoanId() + ")");
        return loan;
    }

    public void returnBook(String loanId) {
        LoanRecord loan = loansById.get(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("Loan record not found: " + loanId);
        }
        if (loan.isReturned()) {
            throw new IllegalStateException("Loan " + loanId + " has already been returned.");
        }

        Book book = inventoryService.getBookByIsbn(loan.getBookIsbn());
        Branch branch = branchService.getBranchById(loan.getBranchId());

        loan.markReturned(LocalDate.now());
        book.incrementAvailableCopy();
        branch.addBookCopy(book.getIsbn(), 1);
        inventoryService.syncAvailabilitySets(book);

        LOGGER.info("Returned '" + book.getTitle() + "' (Loan ID: " + loanId + ") to " + branch.getName());

        Queue<Reservation> queue = reservationQueues.get(book.getIsbn());
        if (queue != null && !queue.isEmpty()) {
            Reservation nextReservation = queue.poll();
            if (nextReservation != null && nextReservation.isActive()) {
                nextReservation.deactivate();
                book.setStatus(BookStatus.RESERVED);
                Patron nextPatron = patronService.getPatronById(nextReservation.getPatronId());
                notifyObservers(book, nextPatron);
            }
        }
    }

    public Reservation reserveBook(String isbn, String patronId) {
        Book book = inventoryService.getBookByIsbn(isbn);
        Patron patron = patronService.getPatronById(patronId);

        if (book.isAvailable()) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' is currently available; checkout directly.");
        }

        Reservation reservation = EntityFactory.createReservation(isbn, patronId);
        reservationQueues.computeIfAbsent(isbn, k -> new LinkedList<>()).add(reservation);
        book.setStatus(BookStatus.RESERVED);

        LOGGER.info("Reserved '" + book.getTitle() + "' for " + patron.getName()
                + " (Reservation ID: " + reservation.getReservationId() + ")");
        return reservation;
    }

    public List<Reservation> getPendingReservations(String isbn) {
        Queue<Reservation> queue = reservationQueues.get(isbn);
        return queue == null ? List.of() : new ArrayList<>(queue);
    }

    private void notifyObservers(Book book, Patron patron) {
        for (BookAvailabilityObserver observer : observers) {
            observer.onBookAvailable(book, patron);
        }
    }
}
