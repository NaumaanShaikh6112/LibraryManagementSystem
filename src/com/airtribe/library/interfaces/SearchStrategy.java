package com.airtribe.library.interfaces;

import com.airtribe.library.model.Book;
import java.util.Collection;
import java.util.List;

/**
 * Strategy interface for searching books in the library catalog.
 */
public interface SearchStrategy {
    List<Book> search(Collection<Book> books, String query);
}
