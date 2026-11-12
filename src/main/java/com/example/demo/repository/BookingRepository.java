package com.example.demo.repository;

import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Integer> {
    Optional<Booking> findByBookingRef(String bookingRef);
    List<Booking> findByUserIdOrderByCreatedAtDesc(Integer userId);
    List<Booking> findByStatusAndExpiresAtBefore(BookingStatus status, LocalDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.bookingRef = :ref")
    Optional<Booking> findByBookingRefForUpdate(@Param("ref") String ref);

    long countByUserIdAndStatusAndExpiresAtAfter(Integer userId, BookingStatus status, LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
           UPDATE Booking b SET b.status = com.example.demo.entity.BookingStatus.EXPIRED
           WHERE b.status = com.example.demo.entity.BookingStatus.PENDING AND b.expiresAt < :now
           """)
    int expirePendingBookings(@Param("now") LocalDateTime now);
}