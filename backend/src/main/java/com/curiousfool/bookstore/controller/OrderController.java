package com.curiousfool.bookstore.controller;

import com.curiousfool.bookstore.dto.OrderRequest;
import com.curiousfool.bookstore.model.Order;
import com.curiousfool.bookstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for order operations.
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * POST /api/orders/create – create a new order in PENDING state.
     * Called before initiating Razorpay payment.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            Order order = orderService.createOrder(request);
            return ResponseEntity.ok(Map.of(
                "orderId", order.getId(),
                "totalAmount", order.getTotalAmount(),
                "status", order.getStatus()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/orders/user/{userId} – fetch all orders for a user.
     */
    @GetMapping
    public ResponseEntity<?> getOrders() {
        return ResponseEntity.ok(orderService.getOrders());
    }
}
