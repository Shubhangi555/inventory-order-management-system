
package com.shubhangi.inventorymanagement.repository;

import com.shubhangi.inventorymanagement.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Check whether an email is already registered.
    boolean existsByEmail(String email);

    // Find a customer using their email address.
    Optional<Customer> findByEmail(String email);
}
