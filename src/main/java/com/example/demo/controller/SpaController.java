package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** React handles these URLs. If someone refreshes /movies/1, serve the React page instead of a 404. */
@Controller
public class SpaController {

    @GetMapping({"/movies/{id}", "/shows/{showId}/seats", "/checkout/{ref}",
                 "/my-bookings", "/login", "/register", "/admin", "/admin/*"})
    public String spa() {
        return "forward:/index.html";
    }
}
