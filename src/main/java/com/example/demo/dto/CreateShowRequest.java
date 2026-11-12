package com.example.demo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateShowRequest(@NotNull Integer movieId, @NotNull Integer screenId,
                                @NotNull LocalDateTime startTime,
                                @NotNull @Positive BigDecimal basePrice, String format) {}