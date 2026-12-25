package com.airtribe.library.exception;

/**
 * Thrown when a requested patron cannot be found.
 */
public class PatronNotFoundException extends RuntimeException {
    public PatronNotFoundException(String message) {
        super(message);
    }
}
