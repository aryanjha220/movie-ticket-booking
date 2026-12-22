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
    private final CityRepository cityRepo;
    private final TheaterRepository theaterRepo;
    private final ScreenRepository screenRepo;
    private final SeatRepository seatRepo;
    private final MovieRepository movieRepo;
    private final ShowService showService;

    public DemoDataService(CityRepository cityRepo, TheaterRepository theaterRepo, ScreenRepository screenRepo,
                           SeatRepository seatRepo, MovieRepository movieRepo, ShowService showService) {
        this.cityRepo = cityRepo;
        this.theaterRepo = theaterRepo;
        this.screenRepo = screenRepo;
        this.seatRepo = seatRepo;
        this.movieRepo = movieRepo;
        this.showService = showService;
    }

    @Transactional
    public String seed() {
        if (cityRepo.count() > 0) return "Already seeded";

        List<Movie> movies = List.of(
                createMovie("Avengers: Doomsday", "English", "Action / Sci-Fi", 155),
                createMovie("Dune: Part Three", "English", "Sci-Fi / Adventure", 150),
                createMovie("Mission: Impossible – The Final Reckoning", "English", "Action / Thriller", 169),
                createMovie("Devara: Part 1", "Telugu", "Action / Drama", 178),
                createMovie("Avatar: Fire and Ash", "English", "Sci-Fi / Adventure", 190),
                createMovie("The Batman: Part II", "English", "Action / Crime", 165),
                createMovie("Interstellar (Re-Release)", "English", "Sci-Fi / Drama", 169),
                createMovie("Spider-Man: Beyond the Spider-Verse", "English", "Animation / Action", 142),
                createMovie("War 2", "Hindi", "Action / Thriller", 158),
                createMovie("Pushpa 2: The Rule", "Telugu", "Action / Drama", 180)
        );

        City prayagraj = createCity("Prayagraj", "Prayagraj", "Uttar Pradesh");
        City delhi = createCity("Delhi NCR", "New Delhi", "Delhi");
        City mumbai = createCity("Mumbai", "Mumbai Suburban", "Maharashtra");

        Theater pvrPrayagraj = createTheater("PVR Civil Lines", "Civil Lines, Prayagraj", prayagraj);
        Theater inoxPrayagraj = createTheater("INOX Vinayak City Centre", "Sardar Patel Marg, Civil Lines", prayagraj);
        Theater pvrDelhi = createTheater("PVR Director's Cut", "Ambience Mall, Vasant Kunj", delhi);
        Theater pvrMumbai = createTheater("PVR ICON: Infiniti Mall", "Andheri West, Mumbai", mumbai);

        Screen[] allScreens = {
                createScreenWithSeats("Audi 1 (IMAX)", pvrPrayagraj),
                createScreenWithSeats("Audi 2", pvrPrayagraj),
                createScreenWithSeats("Screen 1", inoxPrayagraj),
                createScreenWithSeats("Screen 2", inoxPrayagraj),
                createScreenWithSeats("IMAX Audi 1", pvrDelhi),
                createScreenWithSeats("Gold Class 2", pvrDelhi),
                createScreenWithSeats("IMAX Audi 1", pvrMumbai),
                createScreenWithSeats("4DX Audi 2", pvrMumbai)
        };

        int[] hours = {10, 14, 19};
        String[] formats = {"IMAX 3D", "IMAX 2D", "2D", "4DX"};
        BigDecimal[] prices = {
                new BigDecimal("350"),
                new BigDecimal("320"),
                new BigDecimal("240"),
                new BigDecimal("380")
        };

        int showCount = 0;
        for (int day = 0; day < 7; day++) {
            LocalDate date = LocalDate.now().plusDays(day);
            for (int s = 0; s < allScreens.length; s++) {
                for (int h = 0; h < hours.length; h++) {
                    int idx = (day + s + h) % movies.size();
                    Movie movie = movies.get(idx);
                    int fmtIdx = idx % formats.length;
                    showService.createShow(new CreateShowRequest(
                            movie.getId(),
                            allScreens[s].getId(),
                            date.atTime(hours[h], 0),
                            prices[fmtIdx],
                            formats[fmtIdx]
                    ));
                    showCount++;
                }
            }
        }

        return "Seeded: 3 cities, 4 theaters, 8 screens (800 seats), " + movies.size() + " movies, and " + showCount + " showtimes";
    }

    private City createCity(String name, String district, String state) {
        City c = new City();
        c.setName(name);
        c.setDistrict(district);
        c.setState(state);
        return cityRepo.save(c);
    }

    private Theater createTheater(String name, String address, City city) {
        Theater t = new Theater();
        t.setName(name);
        t.setAddress(address);
        t.setCity(city);
        return theaterRepo.save(t);
    }

    private Screen createScreenWithSeats(String name, Theater theater) {
        Screen screen = new Screen();
        screen.setName(name);
        screen.setTotalSeats(100);
        screen.setTheater(theater);
        screenRepo.save(screen);

        List<Seat> seats = new ArrayList<>();
        for (char row = 'A'; row <= 'J'; row++) {
            SeatType type = row <= 'D' ? SeatType.REGULAR : row <= 'H' ? SeatType.PREMIUM : SeatType.RECLINER;
            for (int n = 1; n <= 10; n++) {
                Seat s = new Seat();
                s.setRowLabel(String.valueOf(row));
                s.setSeatNumber(n);
                s.setSeatType(type);
                s.setScreen(screen);
                seats.add(s);
            }
        }
        seatRepo.saveAll(seats);
        return screen;
    }

    private Movie createMovie(String title, String language, String genre, int durationMinutes) {
        Movie m = new Movie();
        m.setTitle(title);
        m.setLanguage(language);
        m.setGenre(genre);
        m.setDurationMinutes(durationMinutes);
        m.setActive(true);
        return movieRepo.save(m);
    }
}