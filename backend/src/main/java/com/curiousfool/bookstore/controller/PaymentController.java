package com.curiousfool.bookstore.controller;

import com.curiousfool.bookstore.dto.PaymentVerifyRequest;
import com.curiousfool.bookstore.service.PaymentService;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for Razorpay payment operations.
 *
 * Flow:
 *  1. Frontend calls POST /api/payment/create-order with our internal orderId
 *  2. Backend creates Razorpay order and returns razorpayOrderId + keyId
 *  3. Frontend opens Razorpay checkout modal
 *  4. On payment success, frontend calls POST /api/payment/verify
 *  5. Backend verifies HMAC-SHA256 signature; updates order status to PAID
 */
@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * POST /api/payment/create-order
     * Creates a Razorpay order for the given internal order ID.
     * Returns: razorpayOrderId, amount (paise), currency, keyId
     */
    @PostMapping("/create-order")
    public ResponseEntity<?> createRazorpayOrder(@RequestBody Map<String, Long> request) {
        Long orderId = request.get("orderId");
        if (orderId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "orderId is required"));
        }
        try {
            Map<String, Object> response = paymentService.createRazorpayOrder(orderId);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to create Razorpay order: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /api/payment/verify
     * Verifies Razorpay payment signature using Utils.verifyPaymentSignature().
     * Updates order status to PAID on success.
     *
     * Expected body fields:
     *   razorpay_order_id   – from Razorpay
     *   razorpay_payment_id – from Razorpay
     *   razorpay_signature  – from Razorpay
     *   orderId             – our internal order ID
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody PaymentVerifyRequest verifyRequest) {
        try {
            Map<String, Object> response = paymentService.verifyPayment(verifyRequest);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            // Signature verification failed – payment is invalid
            return ResponseEntity.status(400)
                    .body(Map.of(
                        "success", false,
                        "error", "Payment verification failed: invalid signature"
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}
