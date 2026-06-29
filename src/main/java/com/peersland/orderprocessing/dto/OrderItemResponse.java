package com.peersland.orderprocessing.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response payload representing a single item within an order.
 */
@Data
@Builder
public class OrderItemResponse {
    private UUID id;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
}
