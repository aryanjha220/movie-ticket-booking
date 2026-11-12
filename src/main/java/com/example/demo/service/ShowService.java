package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShowService {
    private static final int CLEANING_BUFFER_MINUTES = 15;

    private final MovieRepository movieRepo;
    private final ScreenRepository screenRepo;
    private final SeatRepository seatRepo;
    private final ShowRepository showRepo;
    private final ShowSeatRepository showSeatRepo;

    public ShowService(MovieRepository movieRepo, ScreenRepository screenRepo, SeatRepository seatRepo,
                       ShowRepository showRepo, ShowSeatRepository showSeatRepo) {
        this.movieRepo = movieRepo; this.screenRepo = screenRepo; this.seatRepo = seatRepo;
        this.showRepo = showRepo; this.showSeatRepo = showSeatRepo;
    }

    @Transactional
    public Show createShow(CreateShowRequest r) {
        Movie movie = movieRepo.findById(r.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        Screen screen = screenRepo.findById(r.screenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        if (!r.startTime().isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Show must start in the future");

        int duration = movie.getDurationMinutes() != null ? movie.getDurationMinutes() : 120;
        LocalDateTime end = r.startTime().plusMinutes(duration + CLEANING_BUFFER_MINUTES);

        if (showRepo.existsOverlappingShow(screen.getId(), r.startTime(), end))
            throw new IllegalArgumentException("This screen already has a show in that time slot");

        List<Seat> seats = seatRepo.findByScreenId(screen.getId());
        if (seats.isEmpty()) throw new IllegalArgumentException("Screen has no seats configured");

        Show show = new Show();
        show.setMovie(movie); show.setScreen(screen);
        show.setStartTime(r.startTime()); show.setEndTime(end);
        show.setBasePrice(r.basePrice()); show.setFormat(r.format());
        showRepo.save(show);

        List<ShowSeat> inventory = seats.stream().map(seat -> {
            ShowSeat ss = new ShowSeat();
            ss.setShow(show);
            ss.setSeat(seat);
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setPrice(r.basePrice().multiply(seat.getSeatType().getMultiplier())
                    .setScale(2, RoundingMode.HALF_UP));
            return ss;
        }).toList();
        showSeatRepo.saveAll(inventory);
        return show;
    }

    /** Seat map for the UI. An expired hold is shown as AVAILABLE even before the job runs. */
    @Transactional(readOnly = true)
    public List<SeatDto> seatMap(Integer showId) {
        LocalDateTime now = LocalDateTime.now();
        return showSeatRepo.findSeatMap(showId).stream().map(ss -> {
            SeatStatus status = ss.getStatus();
            if (status == SeatStatus.HELD && ss.getHoldExpiresAt() != null
                    && ss.getHoldExpiresAt().isBefore(now)) status = SeatStatus.AVAILABLE;
            return new SeatDto(ss.getId(), ss.getSeat().getLabel(),
                    ss.getSeat().getSeatType(), ss.getPrice(), status);
        }).toList();
    }
}