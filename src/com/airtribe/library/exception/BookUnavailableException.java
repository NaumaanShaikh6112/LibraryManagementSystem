package com.airtribe.library.exception;

/**
 * Thrown when a book has no available copies for checkout or transfer.
 */
public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(String message) {
        super(message);
    }
}
