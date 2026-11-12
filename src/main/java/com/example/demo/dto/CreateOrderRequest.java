package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(@NotBlank String bookingRef) {}
