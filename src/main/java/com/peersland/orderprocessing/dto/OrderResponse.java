package com.peersland.orderprocessing.dto;

import com.peersland.orderprocessing.entity.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response payload representing an order and its details.
 */
@Data
@Builder
public class OrderResponse {
    private UUID id;
    private String customerName;
    private OrderStatus status;
    private List<OrderItemResponse> items;
    private BigDecimal totalAmount;
    private Instant createdAt;
    private Instant updatedAt;
}
