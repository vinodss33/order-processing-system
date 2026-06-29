package com.peersland.orderprocessing.controller;

import com.peersland.orderprocessing.dto.CreateOrderRequest;
import com.peersland.orderprocessing.dto.OrderItemRequest;
import com.peersland.orderprocessing.dto.OrderResponse;
import com.peersland.orderprocessing.entity.OrderStatus;
import com.peersland.orderprocessing.exception.InvalidOrderStateException;
import com.peersland.orderprocessing.exception.OrderNotFoundException;
import com.peersland.orderprocessing.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    private final UUID orderId = UUID.randomUUID();

    private OrderResponse buildResponse(OrderStatus status) {
        return OrderResponse.builder()
                .id(orderId)
                .customerName("John Doe")
                .status(status)
                .totalAmount(BigDecimal.valueOf(999.99))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .items(List.of())
                .build();
    }

    @Test
    void createOrder_shouldReturn201() throws Exception {
        OrderItemRequest itemReq = new OrderItemRequest();
        itemReq.setProductName("Laptop");
        itemReq.setQuantity(1);
        itemReq.setPrice(BigDecimal.valueOf(999.99));

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setItems(List.of(itemReq));

        when(orderService.createOrder(any())).thenReturn(buildResponse(OrderStatus.PENDING));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void createOrder_shouldReturn400_whenInvalidRequest() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("");
        request.setItems(List.of());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrder_shouldReturn200() throws Exception {
        when(orderService.getOrder(orderId)).thenReturn(buildResponse(OrderStatus.PENDING));

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getOrder_shouldReturn404_whenNotFound() throws Exception {
        when(orderService.getOrder(orderId)).thenThrow(new OrderNotFoundException(orderId));

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void listOrders_shouldReturn200WithPagination() throws Exception {
        Page<OrderResponse> page = new PageImpl<>(List.of(buildResponse(OrderStatus.PENDING)));
        when(orderService.listOrders(eq(null), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listOrders_shouldFilterByStatus() throws Exception {
        Page<OrderResponse> page = new PageImpl<>(List.of());
        when(orderService.listOrders(eq(OrderStatus.SHIPPED), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/orders").param("status", "SHIPPED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void updateStatus_shouldReturn200() throws Exception {
        when(orderService.updateStatus(eq(orderId), eq(OrderStatus.SHIPPED)))
                .thenReturn(buildResponse(OrderStatus.SHIPPED));

        mockMvc.perform(patch("/api/orders/{id}/status", orderId).param("status", "SHIPPED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
    }

    @Test
    void updateStatus_shouldReturn400_whenInvalidTransition() throws Exception {
        when(orderService.updateStatus(eq(orderId), eq(OrderStatus.DELIVERED)))
                .thenThrow(new InvalidOrderStateException("Cannot transition from PENDING to DELIVERED"));

        mockMvc.perform(patch("/api/orders/{id}/status", orderId).param("status", "DELIVERED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot transition from PENDING to DELIVERED"));
    }

    @Test
    void cancelOrder_shouldReturn200() throws Exception {
        when(orderService.cancelOrder(orderId)).thenReturn(buildResponse(OrderStatus.CANCELLED));

        mockMvc.perform(post("/api/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelOrder_shouldReturn400_whenNotPending() throws Exception {
        when(orderService.cancelOrder(orderId))
                .thenThrow(new InvalidOrderStateException("Order can only be cancelled in PENDING status"));

        mockMvc.perform(post("/api/orders/{id}/cancel", orderId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }
}
