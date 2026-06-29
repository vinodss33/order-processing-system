package com.peersland.orderprocessing.service;

import com.peersland.orderprocessing.dto.CreateOrderRequest;
import com.peersland.orderprocessing.dto.OrderItemRequest;
import com.peersland.orderprocessing.dto.OrderResponse;
import com.peersland.orderprocessing.entity.Order;
import com.peersland.orderprocessing.entity.OrderItem;
import com.peersland.orderprocessing.entity.OrderStatus;
import com.peersland.orderprocessing.exception.InvalidOrderStateException;
import com.peersland.orderprocessing.exception.OrderNotFoundException;
import com.peersland.orderprocessing.mapper.OrderMapper;
import com.peersland.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    private Order sampleOrder;
    private OrderResponse sampleResponse;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        sampleOrder = new Order();
        sampleOrder.setId(orderId);
        sampleOrder.setCustomerName("John Doe");
        sampleOrder.setStatus(OrderStatus.PENDING);
        sampleOrder.setCreatedAt(Instant.now());
        sampleOrder.setUpdatedAt(Instant.now());

        OrderItem item = OrderItem.builder()
                .id(UUID.randomUUID())
                .productName("Laptop")
                .quantity(1)
                .price(BigDecimal.valueOf(999.99))
                .order(sampleOrder)
                .build();
        sampleOrder.getItems().add(item);

        sampleResponse = OrderResponse.builder()
                .id(orderId)
                .customerName("John Doe")
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(999.99))
                .build();
    }

    @Test
    void createOrder_shouldCreateAndReturnOrder() {
        OrderItemRequest itemReq = new OrderItemRequest();
        itemReq.setProductName("Laptop");
        itemReq.setQuantity(1);
        itemReq.setPrice(BigDecimal.valueOf(999.99));

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setItems(List.of(itemReq));

        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);
        when(orderMapper.toResponse(sampleOrder)).thenReturn(sampleResponse);

        OrderResponse result = orderService.createOrder(request);

        assertThat(result.getCustomerName()).isEqualTo("John Doe");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void getOrder_shouldReturnOrder_whenExists() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(orderMapper.toResponse(sampleOrder)).thenReturn(sampleResponse);

        OrderResponse result = orderService.getOrder(orderId);

        assertThat(result.getId()).isEqualTo(orderId);
        verify(orderRepository).findById(orderId);
    }

    @Test
    void getOrder_shouldThrowException_whenNotFound() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(orderId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(orderId.toString());
    }

    @Test
    void listOrders_shouldReturnAllOrders_whenNoStatusFilter() {
        Pageable pageable = PageRequest.of(0, 10);
        when(orderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(sampleOrder)));
        when(orderMapper.toResponse(sampleOrder)).thenReturn(sampleResponse);

        Page<OrderResponse> result = orderService.listOrders(null, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(orderRepository).findAll(pageable);
    }

    @Test
    void listOrders_shouldFilterByStatus() {
        Pageable pageable = PageRequest.of(0, 10);
        when(orderRepository.findByStatus(OrderStatus.PENDING, pageable))
                .thenReturn(new PageImpl<>(List.of(sampleOrder)));
        when(orderMapper.toResponse(sampleOrder)).thenReturn(sampleResponse);

        Page<OrderResponse> result = orderService.listOrders(OrderStatus.PENDING, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(orderRepository).findByStatus(OrderStatus.PENDING, pageable);
    }

    @Test
    void cancelOrder_shouldCancel_whenPending() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(sampleOrder)).thenReturn(sampleOrder);

        OrderResponse cancelledResponse = OrderResponse.builder()
                .id(orderId).status(OrderStatus.CANCELLED).build();
        when(orderMapper.toResponse(sampleOrder)).thenReturn(cancelledResponse);

        OrderResponse result = orderService.cancelOrder(orderId);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(sampleOrder.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancelOrder_shouldThrow_whenNotPending() {
        sampleOrder.setStatus(OrderStatus.SHIPPED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(InvalidOrderStateException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void updateStatus_shouldTransition_whenValid() {
        sampleOrder.setStatus(OrderStatus.PROCESSING);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(sampleOrder)).thenReturn(sampleOrder);

        OrderResponse shippedResponse = OrderResponse.builder()
                .id(orderId).status(OrderStatus.SHIPPED).build();
        when(orderMapper.toResponse(sampleOrder)).thenReturn(shippedResponse);

        OrderResponse result = orderService.updateStatus(orderId, OrderStatus.SHIPPED);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void updateStatus_shouldThrow_whenInvalidTransition() {
        sampleOrder.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

        assertThatThrownBy(() -> orderService.updateStatus(orderId, OrderStatus.DELIVERED))
                .isInstanceOf(InvalidOrderStateException.class)
                .hasMessageContaining("Cannot transition");
    }

    @Test
    void processPendingOrders_shouldMovePendingToProcessing() {
        Order pending1 = new Order();
        pending1.setId(UUID.randomUUID());
        pending1.setStatus(OrderStatus.PENDING);

        Order pending2 = new Order();
        pending2.setId(UUID.randomUUID());
        pending2.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(List.of(pending1, pending2));

        orderService.processPendingOrders();

        assertThat(pending1.getStatus()).isEqualTo(OrderStatus.PROCESSING);
        assertThat(pending2.getStatus()).isEqualTo(OrderStatus.PROCESSING);
        verify(orderRepository).saveAll(List.of(pending1, pending2));
    }
}
