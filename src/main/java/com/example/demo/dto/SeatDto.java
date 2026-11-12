package com.example.demo.dto;

import com.example.demo.entity.*;
import java.math.BigDecimal;

public record SeatDto(Integer showSeatId, String label, SeatType type,
                      BigDecimal price, SeatStatus status) {}