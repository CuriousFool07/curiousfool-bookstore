package com.curiousfool.bookstore.dto;

public class PaymentVerifyRequest {

    // Exact field names matching what Razorpay sends to frontend
    private String razorpay_order_id;
    private String razorpay_payment_id;
    private String razorpay_signature;

    // Our internal DB order ID
    private Long orderId;

    public PaymentVerifyRequest() {}

    public String getRazorpay_order_id() { return razorpay_order_id; }
    public void setRazorpay_order_id(String razorpay_order_id) { this.razorpay_order_id = razorpay_order_id; }

    public String getRazorpay_payment_id() { return razorpay_payment_id; }
    public void setRazorpay_payment_id(String razorpay_payment_id) { this.razorpay_payment_id = razorpay_payment_id; }

    public String getRazorpay_signature() { return razorpay_signature; }
    public void setRazorpay_signature(String razorpay_signature) { this.razorpay_signature = razorpay_signature; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
}
