package com.peersland.orderprocessing.exception;

import java.util.UUID;

/**
 * Thrown when an order cannot be found by the given ID.
 */
public class OrderNotFoundException extends RuntimeException {

    /**
     * Constructs exception with order ID details.
     *
     * @param id the order UUID that was not found
     */
    public OrderNotFoundException(UUID id) {
        super("Order not found with id: " + id);
    }
}
