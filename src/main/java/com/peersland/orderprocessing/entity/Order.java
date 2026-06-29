package com.peersland.orderprocessing.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a customer order in the system.
 * Contains order metadata, status, and associated line items.
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    private UUID id;

    private String customerName;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Instant createdAt;
    private Instant updatedAt;

    @Version
    private Long version;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Adds an item to the order and sets the bidirectional relationship.
     *
     * @param item the order item to add
     */
    public void addItem(OrderItem item) {
        item.setOrder(this);
        this.items.add(item);
    }

    /**
     * Checks whether the order can be cancelled.
     * Only orders in PENDING status are eligible for cancellation.
     *
     * @return true if the order is in PENDING status
     */
    public boolean canBeCancelled() {
        return this.status == OrderStatus.PENDING;
    }

    /**
     * Validates whether a status transition is allowed based on the current status.
     *
     * @param newStatus the target status
     * @return true if the transition is valid
     */
    public boolean canTransitionTo(OrderStatus newStatus) {
        return switch (this.status) {
            case PENDING ->
                    newStatus == OrderStatus.PROCESSING ||
                            newStatus == OrderStatus.CANCELLED;

            case PROCESSING ->
                    newStatus == OrderStatus.SHIPPED;

            case SHIPPED ->
                    newStatus == OrderStatus.DELIVERED;

            default -> false;
        };
    }
}
