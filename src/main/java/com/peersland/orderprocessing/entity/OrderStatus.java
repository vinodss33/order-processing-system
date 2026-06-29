package com.peersland.orderprocessing.entity;

/**
 * Defines the possible statuses of an order throughout its lifecycle.
 * Valid transitions: PENDING → PROCESSING → SHIPPED → DELIVERED.
 * An order can also be CANCELLED from PENDING status.
 */
public enum OrderStatus {
    PENDING,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
