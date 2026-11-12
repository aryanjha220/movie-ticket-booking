package com.example.demo.dto;
import jakarta.validation.constraints.*;

public record ScreenRequest(@NotBlank String name, @NotNull Integer theaterId,
                            @Min(1) @Max(26) int rows, @Min(1) @Max(30) int seatsPerRow) {}