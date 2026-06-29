package com.peersland.orderprocessing.mapper;

import com.peersland.orderprocessing.dto.*;
import com.peersland.orderprocessing.entity.Order;
import com.peersland.orderprocessing.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Maps between Order/OrderItem entities and their corresponding DTOs.
 */
@Component
public class OrderMapper {

    /**
     * Converts an Order entity to an OrderResponse DTO, including computed total amount.
     *
     * @param order the order entity
     * @return the order response DTO
     */
    public OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getItems().stream().map(this::toItemResponse).toList())
                .totalAmount(order.getItems().stream()
                        .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .build();
    }

    /**
     * Converts an OrderItem entity to an OrderItemResponse DTO.
     *
     * @param item the order item entity
     * @return the order item response DTO
     */
    private OrderItemResponse toItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
}
