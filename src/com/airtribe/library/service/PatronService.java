package com.airtribe.library.service;

import com.airtribe.library.exception.PatronNotFoundException;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.util.LoggerUtil;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Manages library patrons and their borrowing history.
 */
public class PatronService {
    private static final Logger LOGGER = LoggerUtil.getLogger(PatronService.class);
    private final Map<String, Patron> patrons = new HashMap<>();

    public void addPatron(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron cannot be null.");
        }
        patrons.put(patron.getId(), patron);
        LOGGER.info("Registered patron: " + patron.getName() + " (ID " + patron.getId() + ")");
    }

    public void updatePatron(String id, String name, String email, Set<String> preferredGenres) {
        Patron patron = getPatronById(id);
        patron.setName(name);
        patron.setEmail(email);
        if (preferredGenres != null) {
            for (String genre : preferredGenres) {
                patron.addPreferredGenre(genre);
            }
        }
        LOGGER.info("Updated patron: " + patron.getName() + " (ID " + id + ")");
    }

    public Patron getPatronById(String id) {
        Patron patron = patrons.get(id);
        if (patron == null) {
            throw new PatronNotFoundException("Patron not found with ID: " + id);
        }
        return patron;
    }

    public Collection<Patron> getAllPatrons() {
        return Collections.unmodifiableCollection(patrons.values());
    }

    public void recordLoan(String patronId, LoanRecord record) {
        Patron patron = getPatronById(patronId);
        patron.addLoanRecord(record);
    }
}
