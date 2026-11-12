package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.exception.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private static final int MAX_SEATS_PER_BOOKING = 6;
    private static final int MAX_PENDING_BOOKINGS_PER_USER = 2;

    private final ShowSeatRepository showSeatRepo;
    private final BookingRepository bookingRepo;
    private final UserRepository userRepo;
    private final ShowRepository showRepo;
    private final long holdMinutes;

    public BookingService(ShowSeatRepository showSeatRepo, BookingRepository bookingRepo,
                          UserRepository userRepo, ShowRepository showRepo,
                          @Value("${app.booking.hold-minutes}") long holdMinutes) {
        this.showSeatRepo = showSeatRepo; this.bookingRepo = bookingRepo;
        this.userRepo = userRepo; this.showRepo = showRepo; this.holdMinutes = holdMinutes;
    }

    // ───────────── 1. HOLD ─────────────
    @Transactional
    public BookingResponse holdSeats(String email, HoldSeatsRequest req) {
        List<Integer> ids = req.seatIds().stream().distinct().sorted().toList();
        if (ids.size() > MAX_SEATS_PER_BOOKING)
            throw new IllegalArgumentException("You can book at most " + MAX_SEATS_PER_BOOKING + " seats at once");

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Show show = showRepo.findById(req.showId()).filter(Show::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));

        LocalDateTime now = LocalDateTime.now();
        if (!show.getStartTime().isAfter(now))
            throw new IllegalArgumentException("This show has already started");

        if (bookingRepo.countByUserIdAndStatusAndExpiresAtAfter(user.getId(), BookingStatus.PENDING, now)
                >= MAX_PENDING_BOOKINGS_PER_USER)
            throw new IllegalArgumentException("You have too many unpaid bookings. Complete or cancel one first.");

        List<ShowSeat> seats = showSeatRepo.findByIdInForUpdate(ids);
        if (seats.size() != ids.size())
            throw new IllegalArgumentException("Some selected seats do not exist");

        for (ShowSeat ss : seats) {
            if (!ss.getShow().getId().equals(show.getId()))
                throw new IllegalArgumentException("All seats must belong to the selected show");
            if (!isFree(ss, now))
                throw new SeatNotAvailableException("Seat " + ss.getSeat().getLabel() + " is no longer available");
        }

        LocalDateTime expiresAt = now.plusMinutes(holdMinutes);
        BigDecimal total = seats.stream().map(ShowSeat::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

        Booking booking = new Booking();
        booking.setBookingRef(UUID.randomUUID().toString());
        booking.setUser(user);
        booking.setShow(show);
        booking.setStatus(BookingStatus.PENDING);
        booking.setTotalAmount(total);
        booking.setCreatedAt(now);
        booking.setExpiresAt(expiresAt);
        bookingRepo.save(booking);

        for (ShowSeat ss : seats) {
            ss.setStatus(SeatStatus.HELD);
            ss.setHeldBy(user);
            ss.setHoldExpiresAt(expiresAt);
            ss.setBooking(booking);
        }
        return toResponse(booking, seats);
    }

    private boolean isFree(ShowSeat ss, LocalDateTime now) {
        return ss.getStatus() == SeatStatus.AVAILABLE
                || (ss.getStatus() == SeatStatus.HELD && ss.getHoldExpiresAt() != null
                && ss.getHoldExpiresAt().isBefore(now));
    }

    // ───────────── 2. CONFIRM (internal) ─────────────
    @Transactional
    public BookingResponse confirmBooking(String bookingRef) {
        Booking booking = bookingRepo.findByBookingRefForUpdate(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CONFIRMED)
            return toResponse(booking, showSeatRepo.findByBookingId(booking.getId()));

        if (booking.getStatus() != BookingStatus.PENDING || booking.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new BookingExpiredException("This booking has expired");

        List<ShowSeat> seats = showSeatRepo.findByBookingIdForUpdate(booking.getId());
        boolean intact = !seats.isEmpty() && seats.stream().allMatch(s ->
                s.getStatus() == SeatStatus.HELD
                        && s.getBooking() != null && s.getBooking().getId().equals(booking.getId()));
        if (!intact) throw new BookingExpiredException("Your seat hold is no longer valid");

        for (ShowSeat ss : seats) {
            ss.setStatus(SeatStatus.BOOKED);
            ss.setHoldExpiresAt(null);
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return toResponse(booking, seats);
    }

    // ───────────── 3. CANCEL ─────────────
    @Transactional
    public void cancelHold(String email, String bookingRef) {
        Booking booking = bookingRepo.findByBookingRefForUpdate(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        assertOwner(booking, email);
        if (booking.getStatus() != BookingStatus.PENDING)
            throw new IllegalArgumentException("Only unpaid bookings can be cancelled here");

        for (ShowSeat ss : showSeatRepo.findByBookingIdForUpdate(booking.getId())) {
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setHoldExpiresAt(null);
            ss.setHeldBy(null);
            ss.setBooking(null);
        }
        booking.setStatus(BookingStatus.CANCELLED);
    }

    // ───────────── 4. READS ─────────────
    @Transactional(readOnly = true)
    public BookingResponse getBooking(String email, String bookingRef) {
        Booking b = bookingRepo.findByBookingRef(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        assertOwner(b, email);
        return toResponse(b, showSeatRepo.findByBookingId(b.getId()));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String email) {
        User user = userRepo.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookingRepo.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(b -> toResponse(b, showSeatRepo.findByBookingId(b.getId()))).toList();
    }

    private void assertOwner(Booking b, String email) {
        if (!b.getUser().getEmail().equals(email))
            throw new AccessDeniedException("Not your booking");
    }

    private BookingResponse toResponse(Booking b, List<ShowSeat> seats) {
        Show s = b.getShow();
        return new BookingResponse(b.getBookingRef(), b.getStatus(), s.getId(),
                s.getMovie().getTitle(), s.getScreen().getTheater().getName(), s.getStartTime(),
                seats.stream().map(ss -> ss.getSeat().getLabel()).toList(),
                b.getTotalAmount(), b.getExpiresAt());
    }
}