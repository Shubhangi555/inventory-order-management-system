package com.shubhangi.inventorymanagement.repository;

import com.shubhangi.inventorymanagement.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Fetch the customer along with the order to avoid lazy-loading issues.
    @Query("""
            SELECT o FROM Order o
            JOIN FETCH o.customer
            WHERE o.id = :orderId
            """)
    Optional<Order> findByIdWithCustomer(@Param("orderId") Long orderId);

    // Fetch all orders with their customers in a single query.
    @Query("""
            SELECT o FROM Order o
            JOIN FETCH o.customer
            ORDER BY o.orderDate DESC
            """)
    List<Order> findAllWithCustomer();
}