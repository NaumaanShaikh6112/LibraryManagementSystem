package com.airtribe.library.interfaces;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Patron;

/**
 * Observer interface for receiving notifications when a reserved book becomes available.
 */
public interface BookAvailabilityObserver {
    void onBookAvailable(Book book, Patron patron);
}
