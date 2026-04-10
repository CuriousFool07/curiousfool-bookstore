package com.curiousfool.bookstore.service;

import com.curiousfool.bookstore.dto.OrderRequest;
import com.curiousfool.bookstore.model.*;
import com.curiousfool.bookstore.repository.BookRepository;
import com.curiousfool.bookstore.repository.CartItemRepository;
import com.curiousfool.bookstore.repository.OrderRepository;
import com.curiousfool.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for creating orders and retrieving order history.
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    /**
     * Create a new order in PENDING state.
     * Calculates total from current book prices.
     * Clears the user's cart after order creation.
     */
    @Transactional
    public Order createOrder(OrderRequest request) {
        User user = getCurrentUser();

        Order order = new Order();
        order.setUser(user);
        order.setStatus("PENDING");

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        // Build order items from request
        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Book book = bookRepository.findById(itemRequest.getBookId())
                    .orElseThrow(() -> new RuntimeException("Book not found: " + itemRequest.getBookId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setBook(book);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(book.getPrice()); // snapshot price at time of order

            totalAmount += book.getPrice() * itemRequest.getQuantity();
            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        // Clear the cart after order is successfully created
        cartItemRepository.deleteByUserId(user.getId());

        return savedOrder;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Fetch all orders for a given user, ordered by most recent first.
     */
    public List<Order> getOrders() {

        User user = getCurrentUser();

        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    /**
     * Update order with Razorpay order ID (called after Razorpay order creation).
     */
    @Transactional
    public Order updateRazorpayOrderId(Long orderId, String razorpayOrderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setRazorpayOrderId(razorpayOrderId);
        return orderRepository.save(order);
    }

    /**
     * Mark an order as PAID and store Razorpay payment ID.
     * Called after successful payment signature verification.
     */
    @Transactional
    public Order markOrderAsPaid(Long orderId, String paymentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus("PAID");
        order.setRazorpayPaymentId(paymentId);
        return orderRepository.save(order);
    }
}
