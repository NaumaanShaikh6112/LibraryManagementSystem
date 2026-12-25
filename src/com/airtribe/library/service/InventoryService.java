package com.airtribe.library.service;

import com.airtribe.library.exception.BookNotFoundException;
import com.airtribe.library.interfaces.SearchStrategy;
import com.airtribe.library.model.Book;
import com.airtribe.library.util.LoggerUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Manages the library book catalog, availability tracking, and strategy-based search.
 */
public class InventoryService {
    private static final Logger LOGGER = LoggerUtil.getLogger(InventoryService.class);

    private final Map<String, Book> catalog = new HashMap<>();
    private final Set<String> availableIsbns = new HashSet<>();
    private final Set<String> borrowedIsbns = new HashSet<>();

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }
        if (catalog.containsKey(book.getIsbn())) {
            Book existing = catalog.get(book.getIsbn());
            existing.setTotalCopies(existing.getTotalCopies() + book.getTotalCopies());
            syncAvailabilitySets(existing);
            LOGGER.info("Added copies to existing book: " + existing.getTitle() + " (ISBN " + existing.getIsbn() + ")");
            return;
        }
        catalog.put(book.getIsbn(), book);
        syncAvailabilitySets(book);
        LOGGER.info("Added book to catalog: " + book.getTitle() + " (ISBN " + book.getIsbn() + ")");
    }

    public void removeBook(String isbn) {
        Book removed = catalog.remove(isbn);
        if (removed == null) {
            LOGGER.warning("Remove failed. Book not found for ISBN: " + isbn);
            throw new BookNotFoundException("Book not found with ISBN: " + isbn);
        }
        availableIsbns.remove(isbn);
        borrowedIsbns.remove(isbn);
        LOGGER.info("Removed book from catalog: " + removed.getTitle() + " (ISBN " + isbn + ")");
    }

    public void updateBook(String isbn, String title, String author, int publicationYear, String genre, int totalCopies) {
        Book book = getBookByIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublicationYear(publicationYear);
        book.setGenre(genre);
        book.setTotalCopies(totalCopies);
        syncAvailabilitySets(book);
        LOGGER.info("Updated book metadata: " + book.getTitle() + " (ISBN " + isbn + ")");
    }

    public Book getBookByIsbn(String isbn) {
        Book book = catalog.get(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book not found with ISBN: " + isbn);
        }
        return book;
    }

    public Collection<Book> getAllBooks() {
        return Collections.unmodifiableCollection(catalog.values());
    }

    public List<Book> searchBooks(SearchStrategy strategy, String query) {
        if (strategy == null) {
            throw new IllegalArgumentException("SearchStrategy cannot be null.");
        }
        return strategy.search(catalog.values(), query);
    }

    public List<Book> getAvailableBooks() {
        List<Book> result = new ArrayList<>();
        for (String isbn : availableIsbns) {
            Book book = catalog.get(isbn);
            if (book != null) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> getBorrowedBooks() {
        List<Book> result = new ArrayList<>();
        for (String isbn : borrowedIsbns) {
            Book book = catalog.get(isbn);
            if (book != null) {
                result.add(book);
            }
        }
        return result;
    }

    public int getTotalAvailableCopies() {
        int sum = 0;
        for (Book book : catalog.values()) {
            sum += book.getAvailableCopies();
        }
        return sum;
    }

    public int getTotalBorrowedCopies() {
        int sum = 0;
        for (Book book : catalog.values()) {
            sum += (book.getTotalCopies() - book.getAvailableCopies());
        }
        return sum;
    }

    public void syncAvailabilitySets(Book book) {
        if (book.getAvailableCopies() > 0) {
            availableIsbns.add(book.getIsbn());
        } else {
            availableIsbns.remove(book.getIsbn());
        }

        if (book.getAvailableCopies() < book.getTotalCopies()) {
            borrowedIsbns.add(book.getIsbn());
        } else {
            borrowedIsbns.remove(book.getIsbn());
        }
    }
}
