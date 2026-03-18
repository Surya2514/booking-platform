package com.xyz.booking.controller;

import com.xyz.booking.dto.Dtos;
import com.xyz.booking.service.ShowService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ShowController {

    private final ShowService showService;

    ShowController(ShowService showService) {
        this.showService   = showService;
    }

    /**
     * GET /api/v1/shows?movieId=1&city=Mumbai&date=2024-06-01
     * READ scenario: browse theatres running a movie in a city on a date.
     */
    @GetMapping("/shows")
    public ResponseEntity<List<Dtos.ShowResponse>> browseShows(
            @RequestParam Long   movieId,
            @RequestParam String city,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return ResponseEntity.ok(showService.browseShows(new Dtos.ShowSearchRequest(movieId, city, date)));
    }

    /**
     * GET /api/v1/shows/{showId}/seats
     * Returns seat map with availability status.
     */
    @GetMapping("/shows/{showId}/seats")
    public ResponseEntity<List<Dtos.SeatAvailabilityResponse>> getSeatAvailability(@PathVariable Long showId) {
        return ResponseEntity.ok(showService.getAvailableSeats(showId));
    }
}
