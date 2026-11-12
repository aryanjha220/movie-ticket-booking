package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminCatalogService {
    private final MovieRepository movieRepo; private final CityRepository cityRepo;
    private final TheaterRepository theaterRepo; private final ScreenRepository screenRepo;
    private final SeatRepository seatRepo;

    public AdminCatalogService(MovieRepository movieRepo, CityRepository cityRepo, TheaterRepository theaterRepo,
                               ScreenRepository screenRepo, SeatRepository seatRepo) {
        this.movieRepo = movieRepo; this.cityRepo = cityRepo; this.theaterRepo = theaterRepo;
        this.screenRepo = screenRepo; this.seatRepo = seatRepo;
    }

    @Transactional
    public Movie addMovie(MovieRequest r) {
        Movie m = new Movie();
        m.setTitle(r.title()); m.setLanguage(r.language()); m.setGenre(r.genre());
        m.setDurationMinutes(r.durationMinutes()); m.setDescription(r.description());
        m.setPosterUrl(r.posterUrl()); m.setReleaseDate(r.releaseDate());
        return movieRepo.save(m);
    }

    @Transactional
    public Theater addTheater(TheaterRequest r) {
        City city = cityRepo.findById(r.cityId()).orElseThrow(() -> new ResourceNotFoundException("City not found"));
        Theater t = new Theater();
        t.setName(r.name()); t.setAddress(r.address()); t.setCity(city);
        return theaterRepo.save(t);
    }

    /** Creates the screen AND its physical seat layout. Seat type by row: first 40% regular, next 40% premium, last 20% recliner. */
    @Transactional
    public Screen addScreen(ScreenRequest r) {
        Theater theater = theaterRepo.findById(r.theaterId())
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found"));
        Screen s = new Screen();
        s.setName(r.name()); s.setTheater(theater); s.setTotalSeats(r.rows() * r.seatsPerRow());
        screenRepo.save(s);

        List<Seat> seats = new ArrayList<>();
        for (int i = 0; i < r.rows(); i++) {
            SeatType type = i < Math.ceil(r.rows() * 0.4) ? SeatType.REGULAR
                    : i < Math.ceil(r.rows() * 0.8) ? SeatType.PREMIUM : SeatType.RECLINER;
            for (int n = 1; n <= r.seatsPerRow(); n++) {
                Seat seat = new Seat();
                seat.setRowLabel(String.valueOf((char) ('A' + i)));
                seat.setSeatNumber(n); seat.setSeatType(type); seat.setScreen(s);
                seats.add(seat);
            }
        }
        seatRepo.saveAll(seats);
        return s;
    }
}