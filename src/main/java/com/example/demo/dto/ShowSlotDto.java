package com.example.demo.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowSlotDto(Integer showId, Integer theaterId, String theaterName, String address,
                          String screenName, LocalDateTime startTime, String format, BigDecimal basePrice) {}