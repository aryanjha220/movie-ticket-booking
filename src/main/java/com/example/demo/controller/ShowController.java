package com.example.demo.controller;

import com.example.demo.dto.SeatDto;
import com.example.demo.service.ShowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {
    private final ShowService shows;
    public ShowController(ShowService shows) { this.shows = shows; }

    @GetMapping("/{showId}/seats")
    public List<SeatDto> seats(@PathVariable Integer showId) { return shows.seatMap(showId); }
}