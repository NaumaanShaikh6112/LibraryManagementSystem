package com.airtribe.library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a library member with preferred genres and borrowing history.
 */
public class Patron {
    private final String id;
    private String name;
    private String email;
    private final Set<String> preferredGenres;
    private final List<LoanRecord> borrowingHistory;

    public Patron(String id, String name, String email, Set<String> preferredGenres) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.preferredGenres = preferredGenres != null ? new HashSet<>(preferredGenres) : new HashSet<>();
        this.borrowingHistory = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<String> getPreferredGenres() {
        return Collections.unmodifiableSet(preferredGenres);
    }

    public void addPreferredGenre(String genre) {
        if (genre != null && !genre.isBlank()) {
            preferredGenres.add(genre.trim());
        }
    }

    public List<LoanRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    public void addLoanRecord(LoanRecord record) {
        if (record != null) {
            borrowingHistory.add(record);
        }
    }

    @Override
    public String toString() {
        return String.format("Patron[id=%s, name='%s', email='%s', genres=%s, loans=%d]",
                id, name, email, preferredGenres, borrowingHistory.size());
    }
}
