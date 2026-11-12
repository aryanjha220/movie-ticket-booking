package com.example.demo.entity;

import java.math.BigDecimal;

public enum SeatType {
    REGULAR("1.00"), PREMIUM("1.50"), RECLINER("2.00");

    private final BigDecimal multiplier;
    SeatType(String m) { this.multiplier = new BigDecimal(m); }
    public BigDecimal getMultiplier() { return multiplier; }
}