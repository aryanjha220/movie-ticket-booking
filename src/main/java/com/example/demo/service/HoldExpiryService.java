package com.example.demo.service;

import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HoldExpiryService {
    private final BookingRepository bookingRepo;
    private final ShowSeatRepository showSeatRepo;

    public HoldExpiryService(BookingRepository bookingRepo, ShowSeatRepository showSeatRepo) {
        this.bookingRepo = bookingRepo; this.showSeatRepo = showSeatRepo;
    }

    @Transactional
    public int expireStaleHolds() {
        LocalDateTime now = LocalDateTime.now();
        bookingRepo.expirePendingBookings(now);
        return showSeatRepo.releaseExpiredHolds(now);
    }
}