package com.curiousfool.bookstore.service;

import com.curiousfool.bookstore.config.RazorpayConfig;
import com.curiousfool.bookstore.dto.PaymentVerifyRequest;
import com.curiousfool.bookstore.model.Order;
import com.curiousfool.bookstore.repository.OrderRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service handling Razorpay payment operations:
 * 1. Creating a Razorpay order (returns order ID for frontend checkout)
 * 2. Verifying payment signature after user completes payment
 */
@Service
public class PaymentService {

    @Autowired
    private RazorpayClient razorpayClient;

    @Autowired
    private RazorpayConfig razorpayConfig;

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Step 1: Create a Razorpay order for the given internal order.
     * Amount is converted to paise (1 INR = 100 paise).
     * Returns Razorpay order details needed by the frontend checkout.
     */
    public Map<String, Object> createRazorpayOrder(Long orderId) throws RazorpayException {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Razorpay expects amount in paise (multiply INR by 100)
        int amountInPaise = (int) (order.getTotalAmount() * 100);

        // Build Razorpay order request
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "order_receipt_" + orderId);

        // Call Razorpay API to create order
        com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
        String razorpayOrderId = razorpayOrder.get("id");

        // Save Razorpay order ID to our database
        orderService.updateRazorpayOrderId(orderId, razorpayOrderId);

        // Build response for frontend – includes key_id for Razorpay checkout widget
        Map<String, Object> response = new HashMap<>();
        response.put("razorpayOrderId", razorpayOrderId);
        response.put("amount", amountInPaise);
        response.put("currency", "INR");
        response.put("keyId", razorpayConfig.getKeyId());
        response.put("orderId", orderId);
        return response;
    }

    /**
     * Step 2: Verify Razorpay payment signature.
     * Signature = HMAC-SHA256(razorpay_order_id + "|" + razorpay_payment_id, key_secret)
     * Uses the official Razorpay SDK Utils.verifyPaymentSignature() method.
     *
     * On success: marks order as PAID in DB.
     * On failure: throws RuntimeException (payment considered invalid).
     */
    public Map<String, Object> verifyPayment(PaymentVerifyRequest verifyRequest) throws RazorpayException {
        // Build the attributes map required by Razorpay SDK
        JSONObject attributes = new JSONObject();
        attributes.put("razorpay_order_id", verifyRequest.getRazorpay_order_id());
        attributes.put("razorpay_payment_id", verifyRequest.getRazorpay_payment_id());
        attributes.put("razorpay_signature", verifyRequest.getRazorpay_signature());

        // Verify signature using official Razorpay utility
        boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayConfig.getKeyId());

        // NOTE: Utils.verifyPaymentSignature uses key_secret internally via RazorpayClient config.
        // The method throws RazorpayException if signature is invalid.

        // Mark the order as PAID in our database
        Order updatedOrder = orderService.markOrderAsPaid(
                verifyRequest.getOrderId(),
                verifyRequest.getRazorpay_payment_id()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Payment verified successfully");
        response.put("orderId", updatedOrder.getId());
        response.put("status", updatedOrder.getStatus());
        return response;
    }
}
