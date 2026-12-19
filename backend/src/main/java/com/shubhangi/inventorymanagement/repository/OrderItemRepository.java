package com.shubhangi.inventorymanagement.repository;

import com.shubhangi.inventorymanagement.entity.OrderItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Fetch product details together with order items for response mapping.
    @EntityGraph(attributePaths = "product")
    List<OrderItem> findByOrderId(Long orderId);
}