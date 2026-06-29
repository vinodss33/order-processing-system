package com.peersland.orderprocessing.service;

import com.peersland.orderprocessing.dto.CreateOrderRequest;
import com.peersland.orderprocessing.dto.OrderResponse;
import com.peersland.orderprocessing.entity.Order;
import com.peersland.orderprocessing.entity.OrderItem;
import com.peersland.orderprocessing.entity.OrderStatus;
import com.peersland.orderprocessing.exception.InvalidOrderStateException;
import com.peersland.orderprocessing.exception.OrderNotFoundException;
import com.peersland.orderprocessing.mapper.OrderMapper;
import com.peersland.orderprocessing.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service layer handling order business logic including creation,
 * retrieval, status transitions, cancellation, and scheduled processing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    /**
     * Creates a new order with the given items and sets status to PENDING.
     *
     * @param request the order creation request containing customer name and items
     * @return the created order response
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerName(request.getCustomerName());
        order.setStatus(OrderStatus.PENDING);

        request.getItems().forEach(itemReq -> {
            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .productName(itemReq.getProductName())
                    .quantity(itemReq.getQuantity())
                    .price(itemReq.getPrice())
                    .build();
            order.addItem(item);
        });

        return orderMapper.toResponse(orderRepository.save(order));
    }

    /**
     * Retrieves an order by its unique identifier.
     *
     * @param id the order UUID
     * @return the order response
     * @throws OrderNotFoundException if no order exists with the given ID
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id) {
        return orderMapper.toResponse(findOrder(id));
    }

    /**
     * Lists orders with pagination, optionally filtered by status.
     *
     * @param status   the status to filter by, or null to retrieve all orders
     * @param pageable pagination and sorting parameters
     * @return page of order responses
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> listOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders = (status != null)
                ? orderRepository.findByStatus(status, pageable)
                : orderRepository.findAll(pageable);
        return orders.map(orderMapper::toResponse);
    }

    /**
     * Cancels an order. Only orders in PENDING status can be cancelled.
     *
     * @param id the order UUID
     * @return the updated order response
     * @throws InvalidOrderStateException if the order is not in PENDING status
     */
    @Transactional
    public OrderResponse cancelOrder(UUID id) {
        Order order = findOrder(id);
        if (!order.canBeCancelled()) {
            throw new InvalidOrderStateException("Order can only be cancelled in PENDING status");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    /**
     * Updates the status of an order after validating the transition.
     *
     * @param id        the order UUID
     * @param newStatus the target status
     * @return the updated order response
     * @throws InvalidOrderStateException if the status transition is not allowed
     */
    @Transactional
    public OrderResponse updateStatus(UUID id, OrderStatus newStatus) {
        Order order = findOrder(id);
        if (!order.canTransitionTo(newStatus)) {
            throw new InvalidOrderStateException(
                    "Cannot transition from " + order.getStatus() + " to " + newStatus);
        }
        order.setStatus(newStatus);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    /**
     * Scheduled job that runs every 5 minutes to transition all PENDING orders to PROCESSING.
     */
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void processPendingOrders() {
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
        pendingOrders.forEach(order -> order.setStatus(OrderStatus.PROCESSING));
        orderRepository.saveAll(pendingOrders);
        if (!pendingOrders.isEmpty()) {
            log.info("Moved {} orders from PENDING to PROCESSING", pendingOrders.size());
        }
    }

    private Order findOrder(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}
