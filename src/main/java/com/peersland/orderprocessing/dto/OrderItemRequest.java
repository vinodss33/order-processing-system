package com.peersland.orderprocessing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Request payload for a single item within an order.
 */
@Data
public class OrderItemRequest {
    /** Name of the product being ordered. */
    @NotBlank
    private String productName;

    /** Quantity of the product. Must be a positive integer. */
    @NotNull @Positive
    private Integer quantity;

    /** Unit price of the product. Must be a positive value. */
    @NotNull @Positive
    private BigDecimal price;
}
