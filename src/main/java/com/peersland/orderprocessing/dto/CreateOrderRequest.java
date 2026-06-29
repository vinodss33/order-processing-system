package com.peersland.orderprocessing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * Request payload for creating a new order.
 */
@Data
public class CreateOrderRequest {
    /** Name of the customer placing the order. */
    @NotBlank
    private String customerName;

    /** List of items to include in the order. Must contain at least one item. */
    @NotEmpty @Valid
    private List<OrderItemRequest> items;
}
