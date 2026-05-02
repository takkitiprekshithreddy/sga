package com.library.exception;

/**
 * Custom exception thrown when a duplicate record (e.g., duplicate ISBN) is detected.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
