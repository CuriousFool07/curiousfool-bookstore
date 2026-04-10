package com.curiousfool.bookstore.service;

import com.curiousfool.bookstore.dto.CartRequest;
import com.curiousfool.bookstore.model.Book;
import com.curiousfool.bookstore.model.CartItem;
import com.curiousfool.bookstore.model.User;
import com.curiousfool.bookstore.repository.BookRepository;
import com.curiousfool.bookstore.repository.CartItemRepository;
import com.curiousfool.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service managing the user's shopping cart stored in the database.
 */
@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    /**
     * Fetch all cart items for a user along with the computed total.
     */
    public Map<String, Object> getCart() {

    User user = getCurrentUser();

    List<CartItem> items = cartItemRepository.findByUserId(user.getId());

        // Calculate total price
        double total = items.stream()
                .mapToDouble(item -> item.getBook().getPrice() * item.getQuantity())
                .sum();

        Map<String, Object> response = new HashMap<>();
        response.put("items", items);
        response.put("total", total);
        return response;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Add a book to the cart.
     * If the book is already in the cart, increment the quantity.
     */
    public CartItem addToCart(CartRequest request) {
        User user = getCurrentUser();
        
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new RuntimeException("Book not found"));

        // Check if this book is already in the cart
        Optional<CartItem> existingItem = cartItemRepository
                .findByUserIdAndBookId(user.getId(), request.getBookId());

        if (existingItem.isPresent()) {
            // Update quantity if item already exists
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            return cartItemRepository.save(item);
        } else {
            // Create new cart item
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setBook(book);
            newItem.setQuantity(request.getQuantity());
            return cartItemRepository.save(newItem);
        }
    }

    /**
     * Update the quantity of a specific cart item.
     * If quantity is 0 or less, remove the item.
     */
    public CartItem updateCartItem(CartRequest request) {
        User user = getCurrentUser();

        CartItem item = cartItemRepository
            .findByUserIdAndBookId(user.getId(), request.getBookId())
            .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (request.getQuantity() <= 0) {
            cartItemRepository.delete(item);
            return null;
        }

        item.setQuantity(request.getQuantity());
        return cartItemRepository.save(item);
    }

    /**
     * Remove a specific book from the user's cart.
     */
    @Transactional
    public void removeFromCart(Long bookId) {

        User user = getCurrentUser();

        CartItem item = cartItemRepository
            .findByUserIdAndBookId(user.getId(), bookId)
            .orElseThrow(() -> new RuntimeException("Cart item not found"));

        cartItemRepository.delete(item);
    }

    /**
     * Clear the entire cart for a user (called after order placement).
     */
    @Transactional
    public void clearCart() {

        User user = getCurrentUser();

        cartItemRepository.deleteByUserId(user.getId());
    }
}