package com.peersland.orderprocessing.controller;

import com.peersland.orderprocessing.dto.CreateOrderRequest;
import com.peersland.orderprocessing.dto.OrderResponse;
import com.peersland.orderprocessing.entity.OrderStatus;
import com.peersland.orderprocessing.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller exposing order management endpoints.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Creates a new order.
     *
     * @param request the order creation request
     * @return the created order with HTTP 201 status
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param id the order UUID
     * @return the order details
     */
    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return orderService.getOrder(id);
    }

    /**
     * Lists orders with pagination, optionally filtered by status.
     * Defaults to page 0 with 10 items, sorted by createdAt descending.
     *
     * @param status   optional status filter
     * @param pageable pagination parameters (page, size, sort)
     * @return paginated list of orders
     */
    @GetMapping
    public Page<OrderResponse> listOrders(
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return orderService.listOrders(status, pageable);
    }

    /**
     * Updates the status of an order.
     *
     * @param id     the order UUID
     * @param status the new status
     * @return the updated order
     */
    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable UUID id, @RequestParam OrderStatus status) {
        return orderService.updateStatus(id, status);
    }

    /**
     * Cancels an order. Only PENDING orders can be cancelled.
     *
     * @param id the order UUID
     * @return the cancelled order
     */
    @PostMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable UUID id) {
        return orderService.cancelOrder(id);
    }
}
