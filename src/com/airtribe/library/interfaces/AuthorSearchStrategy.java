package com.airtribe.library.interfaces;

import com.airtribe.library.model.Book;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Searches books by partial, case-insensitive author match.
 */
public class AuthorSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(Collection<Book> books, String query) {
        List<Book> results = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return results;
        }
        String normalized = query.trim().toLowerCase();
        for (Book book : books) {
            if (book.getAuthor().toLowerCase().contains(normalized)) {
                results.add(book);
            }
        }
        return results;
    }
}
