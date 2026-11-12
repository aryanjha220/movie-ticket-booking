package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;
    public BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping("/hold")
    public ResponseEntity<BookingResponse> hold(Authentication auth, @Valid @RequestBody HoldSeatsRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookings.holdSeats(auth.getName(), req));
    }

    @GetMapping("/my")
    public List<BookingResponse> mine(Authentication auth) { return bookings.myBookings(auth.getName()); }

    @GetMapping("/{ref}")
    public BookingResponse get(Authentication auth, @PathVariable String ref) {
        return bookings.getBooking(auth.getName(), ref);
    }

    @DeleteMapping("/{ref}")
    public ResponseEntity<Void> cancel(Authentication auth, @PathVariable String ref) {
        bookings.cancelHold(auth.getName(), ref);
        return ResponseEntity.noContent().build();
    }
}