package com.example.demo.controller;

import com.example.demo.dto.BookingResponse;
import com.example.demo.dto.CreateOrderRequest;
import com.example.demo.dto.OrderResponse;
import com.example.demo.dto.VerifyPaymentRequest;
import com.example.demo.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;

    public PaymentController(PaymentService payments) { this.payments = payments; }

    @PostMapping("/create-order")
    public OrderResponse createOrder(Authentication auth, @Valid @RequestBody CreateOrderRequest req) {
        return payments.createOrder(auth.getName(), req.bookingRef());
    }

    @PostMapping("/verify")
    public BookingResponse verify(Authentication auth, @Valid @RequestBody VerifyPaymentRequest req) {
        return payments.verify(auth.getName(), req);
    }
}
