package com.curiousfool.bookstore.controller;

import com.curiousfool.bookstore.dto.CartRequest;
import com.curiousfool.bookstore.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for cart operations.
 * All endpoints require authentication (JWT token in Authorization header).
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * GET /api/cart – get current user's cart.
     */
    @GetMapping
    public ResponseEntity<?> getCart() {
        return ResponseEntity.ok(cartService.getCart());
    }

    /**
     * POST /api/cart/add – add a book to the cart (or increment quantity).
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody CartRequest request) {
        try {
            return ResponseEntity.ok(cartService.addToCart(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/cart/update – update quantity of a cart item.
     */
    @PutMapping("/update")
    public ResponseEntity<?> updateCart(@RequestBody CartRequest request) {
        try {
            Object result = cartService.updateCartItem(request);
            if (result == null) {
                return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
            }
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/cart/remove?bookId=2
     */
    @DeleteMapping("/remove")
    public ResponseEntity<?> removeFromCart(
            @RequestParam Long bookId) {
        try {
            cartService.removeFromCart(bookId);
            return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
