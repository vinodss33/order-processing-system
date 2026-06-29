package com.peersland.orderprocessing.exception;

/**
 * Thrown when an invalid order state transition is attempted.
 */
public class InvalidOrderStateException extends RuntimeException {

    /**
     * Constructs exception with a descriptive message.
     *
     * @param message details about the invalid state transition
     */
    public InvalidOrderStateException(String message) {
        super(message);
    }
}
