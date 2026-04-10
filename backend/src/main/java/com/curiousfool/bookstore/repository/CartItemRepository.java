package com.curiousfool.bookstore.repository;

import com.curiousfool.bookstore.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for CartItem entity.
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Get all cart items for a user
    List<CartItem> findByUserId(Long userId);

    // Find a specific cart item for a user and book combination
    Optional<CartItem> findByUserIdAndBookId(Long userId, Long bookId);

    // Remove all cart items for a user (after order placement)
    void deleteByUserId(Long userId);
}
