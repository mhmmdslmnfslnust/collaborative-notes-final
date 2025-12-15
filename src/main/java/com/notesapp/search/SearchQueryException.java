package com.notesapp.search;

/**
 * Exception thrown when a search query cannot be parsed
 */
public class SearchQueryException extends RuntimeException {
    
    public SearchQueryException(String message) {
        super(message);
    }
    
    public SearchQueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
