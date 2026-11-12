package com.example.demo.dto;

import com.example.demo.entity.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(String bookingRef, BookingStatus status, Integer showId,
                              String movieTitle, String theaterName, LocalDateTime showTime,
                              List<String> seats, BigDecimal totalAmount, LocalDateTime expiresAt) {}