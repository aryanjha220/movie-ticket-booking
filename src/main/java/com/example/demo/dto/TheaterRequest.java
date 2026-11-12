package com.example.demo.dto;
import jakarta.validation.constraints.*;

public record TheaterRequest(@NotBlank String name, String address, @NotNull Integer cityId) {}