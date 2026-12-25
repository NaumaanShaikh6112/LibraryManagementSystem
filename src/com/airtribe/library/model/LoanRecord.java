package com.airtribe.library.model;

import java.time.LocalDate;

/**
 * Tracks a single book checkout and return transaction.
 */
public class LoanRecord {
    private final String loanId;
    private final String bookIsbn;
    private final String patronId;
    private final String branchId;
    private final LocalDate checkoutDate;
    private LocalDate returnDate;
    private boolean returned;

    public LoanRecord(String loanId, String bookIsbn, String patronId, String branchId, LocalDate checkoutDate) {
        this.loanId = loanId;
        this.bookIsbn = bookIsbn;
        this.patronId = patronId;
        this.branchId = branchId;
        this.checkoutDate = checkoutDate;
        this.returned = false;
    }

    public String getLoanId() {
        return loanId;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getBranchId() {
        return branchId;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returned;
    }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = returnDate;
        this.returned = true;
    }

    @Override
    public String toString() {
        return String.format("LoanRecord[id=%s, isbn=%s, patron=%s, branch=%s, checkout=%s, returned=%s]",
                loanId, bookIsbn, patronId, branchId, checkoutDate, returned);
    }
}
