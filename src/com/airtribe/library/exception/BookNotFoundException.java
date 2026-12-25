package com.airtribe.library.exception;

/**
 * Thrown when a requested book cannot be found in the catalog.
 */
public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String message) {
        super(message);
    }
}
