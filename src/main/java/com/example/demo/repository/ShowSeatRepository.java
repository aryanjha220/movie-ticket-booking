package com.example.demo.repository;

import com.example.demo.entity.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Integer> {

    @Query("SELECT ss FROM ShowSeat ss JOIN FETCH ss.seat WHERE ss.show.id = :showId " +
            "ORDER BY ss.seat.rowLabel, ss.seat.seatNumber")
    List<ShowSeat> findSeatMap(@Param("showId") Integer showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.id IN :ids ORDER BY ss.id")
    List<ShowSeat> findByIdInForUpdate(@Param("ids") List<Integer> ids);

    List<ShowSeat> findByBookingId(Integer bookingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.booking.id = :bookingId ORDER BY ss.id")
    List<ShowSeat> findByBookingIdForUpdate(@Param("bookingId") Integer bookingId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
           UPDATE ShowSeat ss
           SET ss.status = com.example.demo.entity.SeatStatus.AVAILABLE,
               ss.holdExpiresAt = null, ss.heldBy = null, ss.booking = null
           WHERE ss.status = com.example.demo.entity.SeatStatus.HELD
             AND ss.holdExpiresAt < :now
           """)
    int releaseExpiredHolds(@Param("now") LocalDateTime now);
}