package com.example.demo.service;

import com.example.demo.dto.BookingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Sends the ticket email through Resend's HTTPS API.
 * (Railway blocks normal SMTP on non-Pro plans, an HTTPS API works everywhere.)
 * If no API key is set, it just logs and the booking still succeeds.
 */
@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy 'at' h:mm a", Locale.ENGLISH);

    private final RestClient http = RestClient.create();
    private final String apiKey;
    private final String from;

    public EmailService(@Value("${mail.resend.api-key}") String apiKey,
                        @Value("${mail.from}") String from) {
        this.apiKey = apiKey;
        this.from = from;
    }

    public void sendTicket(String to, BookingResponse b) {
        if (apiKey == null || apiKey.isBlank()) {
            log.info("Email not configured, skipping ticket email for booking {}", b.bookingRef());
            return;
        }
        try {
            http.post()
                    .uri("https://api.resend.com/emails")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "from", from,
                            "to", List.of(to),
                            "subject", "Your tickets for " + b.movieTitle(),
                            "html", html(b)))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Ticket email sent for booking {}", b.bookingRef());
        } catch (RuntimeException e) {
            log.warn("Could not send ticket email for booking {}: {}", b.bookingRef(), e.getMessage());
        }
    }

    private String html(BookingResponse b) {
        return "<div style=\"font-family:Arial,sans-serif;max-width:480px\">"
                + "<h2>Your booking is confirmed</h2>"
                + "<p><b>" + esc(b.movieTitle()) + "</b><br>" + esc(b.theaterName()) + "<br>"
                + b.showTime().format(WHEN) + "</p>"
                + "<p>Seats: <b>" + esc(String.join(", ", b.seats())) + "</b><br>"
                + "Total: Rs. " + b.totalAmount() + "</p>"
                + "<p>Booking ID: <code>" + esc(b.bookingRef()) + "</code></p>"
                + "<p>Show this email at the theater. Enjoy the movie!</p></div>";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
