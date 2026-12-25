package com.airtribe.library.interfaces;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Branch;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.model.Reservation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Factory for creating validated domain entities with consistent IDs.
 */
public final class EntityFactory {
    private static final AtomicInteger LOAN_SEQ = new AtomicInteger(1000);
    private static final AtomicInteger RES_SEQ = new AtomicInteger(5000);

    private EntityFactory() {
    }

    public static Book createBook(String isbn, String title, String author, int publicationYear, String genre, int totalCopies) {
        requireNonBlank(isbn, "ISBN");
        requireNonBlank(title, "Title");
        requireNonBlank(author, "Author");
        requireNonBlank(genre, "Genre");
        if (publicationYear <= 0) {
            throw new IllegalArgumentException("Publication year must be positive.");
        }
        if (totalCopies < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }
        return new Book(isbn.trim(), title.trim(), author.trim(), publicationYear, genre.trim(), totalCopies);
    }

    public static Patron createPatron(String id, String name, String email, Set<String> preferredGenres) {
        requireNonBlank(id, "Patron ID");
        requireNonBlank(name, "Patron name");
        requireNonBlank(email, "Patron email");
        return new Patron(id.trim(), name.trim(), email.trim(), preferredGenres);
    }

    public static Branch createBranch(String branchId, String name, String location) {
        requireNonBlank(branchId, "Branch ID");
        requireNonBlank(name, "Branch name");
        requireNonBlank(location, "Branch location");
        return new Branch(branchId.trim(), name.trim(), location.trim());
    }

    public static LoanRecord createLoanRecord(String bookIsbn, String patronId, String branchId) {
        requireNonBlank(bookIsbn, "Book ISBN");
        requireNonBlank(patronId, "Patron ID");
        requireNonBlank(branchId, "Branch ID");
        String loanId = "LN-" + LOAN_SEQ.incrementAndGet();
        return new LoanRecord(loanId, bookIsbn.trim(), patronId.trim(), branchId.trim(), LocalDate.now());
    }

    public static Reservation createReservation(String bookIsbn, String patronId) {
        requireNonBlank(bookIsbn, "Book ISBN");
        requireNonBlank(patronId, "Patron ID");
        String reservationId = "RS-" + RES_SEQ.incrementAndGet();
        return new Reservation(reservationId, bookIsbn.trim(), patronId.trim(), LocalDateTime.now());
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank.");
        }
    }
}
