package com.example.demo.service;

import com.example.demo.dto.CreateShowRequest;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DemoDataService {
    private final CityRepository cityRepo; private final TheaterRepository theaterRepo;
    private final ScreenRepository screenRepo; private final SeatRepository seatRepo;
    private final MovieRepository movieRepo; private final ShowService showService;

    public DemoDataService(CityRepository cityRepo, TheaterRepository theaterRepo, ScreenRepository screenRepo,
                           SeatRepository seatRepo, MovieRepository movieRepo, ShowService showService) {
        this.cityRepo = cityRepo; this.theaterRepo = theaterRepo; this.screenRepo = screenRepo;
        this.seatRepo = seatRepo; this.movieRepo = movieRepo; this.showService = showService;
    }

    @Transactional
    public String seed() {
        if (cityRepo.count() > 0) return "Already seeded";

        City city = new City();
        city.setName("Prayagraj"); city.setDistrict("Prayagraj"); city.setState("Uttar Pradesh");
        cityRepo.save(city);

        Theater theater = new Theater();
        theater.setName("PVR Civil Lines"); theater.setAddress("Civil Lines"); theater.setCity(city);
        theaterRepo.save(theater);

        Screen screen = new Screen();
        screen.setName("Audi 1"); screen.setTotalSeats(100); screen.setTheater(theater);
        screenRepo.save(screen);

        List<Seat> seats = new ArrayList<>();
        for (char row = 'A'; row <= 'J'; row++) {
            SeatType type = row <= 'D' ? SeatType.REGULAR : row <= 'H' ? SeatType.PREMIUM : SeatType.RECLINER;
            for (int n = 1; n <= 10; n++) {
                Seat s = new Seat();
                s.setRowLabel(String.valueOf(row)); s.setSeatNumber(n);
                s.setSeatType(type); s.setScreen(screen);
                seats.add(s);
            }
        }
        seatRepo.saveAll(seats);

        Movie movie = new Movie();
        movie.setTitle("Devara: Part 1"); movie.setLanguage("Telugu"); movie.setGenre("Action");
        movie.setDurationMinutes(178); movie.setActive(true);
        movieRepo.save(movie);

        // Three shows a day for the next 7 days (no overlaps: 10:00, 14:00, 18:00)
        for (int day = 1; day <= 7; day++) {
            LocalDate date = LocalDate.now().plusDays(day);
            for (int hour : new int[]{10, 14, 18}) {
                showService.createShow(new CreateShowRequest(movie.getId(), screen.getId(),
                        date.atTime(hour, 0), new BigDecimal("200"), "2D"));
            }
        }
        return "Seeded: Prayagraj > PVR Civil Lines > Audi 1 (100 seats) > Devara with 21 showtimes";
    }
}
