package com.airtribe.library.service;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.util.LoggerUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Generates book recommendations based on patron borrowing history and preferred genres.
 */
public class RecommendationService {
    private static final Logger LOGGER = LoggerUtil.getLogger(RecommendationService.class);

    private final InventoryService inventoryService;
    private final PatronService patronService;

    public RecommendationService(InventoryService inventoryService, PatronService patronService) {
        this.inventoryService = inventoryService;
        this.patronService = patronService;
    }

    public List<Book> recommendBooks(String patronId, int limit) {
        Patron patron = patronService.getPatronById(patronId);
        Set<String> readIsbns = new HashSet<>();
        Set<String> targetGenres = new HashSet<>();

        for (String genre : patron.getPreferredGenres()) {
            targetGenres.add(genre.toLowerCase());
        }

        for (LoanRecord record : patron.getBorrowingHistory()) {
            readIsbns.add(record.getBookIsbn());
            try {
                Book borrowedBook = inventoryService.getBookByIsbn(record.getBookIsbn());
                targetGenres.add(borrowedBook.getGenre().toLowerCase());
            } catch (RuntimeException ignored) {
                // Book may have been removed from catalog
            }
        }

        List<Book> recommendations = new ArrayList<>();
        for (Book book : inventoryService.getAllBooks()) {
            if (recommendations.size() >= limit) {
                break;
            }
            if (!readIsbns.contains(book.getIsbn())
                    && book.isAvailable()
                    && targetGenres.contains(book.getGenre().toLowerCase())) {
                recommendations.add(book);
            }
        }

        LOGGER.info("Generated " + recommendations.size() + " recommendation(s) for patron " + patron.getName());
        return recommendations;
    }
}
