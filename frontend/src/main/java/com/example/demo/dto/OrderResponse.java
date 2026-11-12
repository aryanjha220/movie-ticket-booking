package com.example.demo.dto;

/** amount is in paise (rupees x 100). keyId is "mock" when no Razorpay keys are configured. */
public record OrderResponse(String orderId, long amount, String currency, String keyId) {}
