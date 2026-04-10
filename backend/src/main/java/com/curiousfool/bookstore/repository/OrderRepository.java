package com.curiousfool.bookstore.repository;

import com.curiousfool.bookstore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Order entity.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get all orders for a specific user, most recent first
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}
