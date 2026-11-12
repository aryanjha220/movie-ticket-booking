package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogService {
    private final CityRepository cityRepo; private final MovieRepository movieRepo;
    private final TheaterRepository theaterRepo; private final ScreenRepository screenRepo;
    private final ShowRepository showRepo;

    public CatalogService(CityRepository cityRepo, MovieRepository movieRepo, TheaterRepository theaterRepo,
                          ScreenRepository screenRepo, ShowRepository showRepo) {
        this.cityRepo = cityRepo; this.movieRepo = movieRepo; this.theaterRepo = theaterRepo;
        this.screenRepo = screenRepo; this.showRepo = showRepo;
    }

    public List<City> cities() { return cityRepo.findAllByOrderByNameAsc(); }

    public List<Movie> movies(Integer cityId) {
        return cityId == null ? movieRepo.findByActiveTrue()
                : movieRepo.findNowShowingInCity(cityId, LocalDateTime.now());
    }

    public List<TheaterDto> theaters(Integer cityId) {
        return theaterRepo.findByCityId(cityId).stream()
                .map(t -> new TheaterDto(t.getId(), t.getName(), t.getAddress())).toList();
    }

    public List<ScreenDto> screens(Integer theaterId) {
        return screenRepo.findByTheaterId(theaterId).stream()
                .map(s -> new ScreenDto(s.getId(), s.getName(), s.getTotalSeats())).toList();
    }

    public List<ShowSlotDto> shows(Integer movieId, Integer cityId, LocalDate date) {
        LocalDateTime from = date.atStartOfDay();
        LocalDateTime now = LocalDateTime.now();
        if (from.isBefore(now)) from = now;                       // hide shows that already started
        LocalDateTime to = date.plusDays(1).atStartOfDay().minusSeconds(1);
        return showRepo.findShowsForMovieInCity(movieId, cityId, from, to).stream()
                .map(s -> new ShowSlotDto(s.getId(), s.getScreen().getTheater().getId(),
                        s.getScreen().getTheater().getName(), s.getScreen().getTheater().getAddress(),
                        s.getScreen().getName(), s.getStartTime(), s.getFormat(), s.getBasePrice())).toList();
    }
}