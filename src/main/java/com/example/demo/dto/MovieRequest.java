package com.example.demo.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MovieRequest(@NotBlank String title, String language, String genre,
                           @Positive Integer durationMinutes, String description,
                           String posterUrl, LocalDate releaseDate) {}