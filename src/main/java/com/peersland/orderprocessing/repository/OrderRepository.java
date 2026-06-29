package com.peersland.orderprocessing.repository;

import com.peersland.orderprocessing.entity.Order;
import com.peersland.orderprocessing.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link Order} entities.
 */
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Finds all orders with the given status (non-paginated, used by scheduled job).
     *
     * @param status the order status to filter by
     * @return list of orders matching the status
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Finds orders with the given status with pagination support.
     *
     * @param status   the order status to filter by
     * @param pageable pagination parameters
     * @return page of orders matching the status
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
