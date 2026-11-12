package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.service.CatalogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalog;
    public CatalogController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping("/cities")
    public List<City> cities() { return catalog.cities(); }

    @GetMapping("/movies")
    public List<Movie> movies(@RequestParam(required = false) Integer cityId) { return catalog.movies(cityId); }

    @GetMapping("/theaters")
    public List<TheaterDto> theaters(@RequestParam Integer cityId) { return catalog.theaters(cityId); }

    @GetMapping("/theaters/{id}/screens")
    public List<ScreenDto> screens(@PathVariable Integer id) { return catalog.screens(id); }

    @GetMapping("/shows")
    public List<ShowSlotDto> shows(@RequestParam Integer movieId, @RequestParam Integer cityId,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return catalog.shows(movieId, cityId, date);
    }
}