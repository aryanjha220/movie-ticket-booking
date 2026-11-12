package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.Show;
import com.example.demo.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DemoDataService demoData;
    private final ShowService shows;
    private final AdminCatalogService catalogAdmin;

    public AdminController(DemoDataService demoData, ShowService shows, AdminCatalogService catalogAdmin) {
        this.demoData = demoData;
        this.shows = shows;
        this.catalogAdmin = catalogAdmin;
    }

    @PostMapping("/setup")
    public ResponseEntity<String> setup() {
        return ResponseEntity.ok(demoData.seed());
    }

    @PostMapping("/movies")
    public ResponseEntity<Map<String, Object>> addMovie(@Valid @RequestBody MovieRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", catalogAdmin.addMovie(r).getId()));
    }

    @PostMapping("/theaters")
    public ResponseEntity<Map<String, Object>> addTheater(@Valid @RequestBody TheaterRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", catalogAdmin.addTheater(r).getId()));
    }

    @PostMapping("/screens")
    public ResponseEntity<Map<String, Object>> addScreen(@Valid @RequestBody ScreenRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", catalogAdmin.addScreen(r).getId()));
    }

    @PostMapping("/shows")
    public ResponseEntity<Map<String, Object>> createShow(@Valid @RequestBody CreateShowRequest req) {
        Show s = shows.createShow(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("showId", s.getId(), "endTime", s.getEndTime()));
    }
}
