package com.curiousfool.bookstore.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Razorpay client configuration.
 * Keys are injected from application.properties – never hardcoded here.
 */
@Configuration
public class RazorpayConfig {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    /**
     * Expose the Razorpay key ID so it can be sent to the frontend.
     */
    public String getKeyId() {
        return keyId;
    }

    /**
     * Creates and returns a configured RazorpayClient bean.
     * Used by PaymentService to create orders.
     */
    @Bean
    public RazorpayClient razorpayClient() throws RazorpayException {
        return new RazorpayClient(keyId, keySecret);
    }
}
