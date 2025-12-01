package com.Plateful.Plateful.exception;

/**
 * Exception thrown when a client exceeds the allowed request rate
 */
public class TooManyRequestsException extends RuntimeException {

    public TooManyRequestsException(String message) {
        super(message);
    }
}


