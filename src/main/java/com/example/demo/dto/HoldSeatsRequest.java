package com.example.demo.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record HoldSeatsRequest(@NotNull Integer showId, @NotEmpty List<Integer> seatIds) {}