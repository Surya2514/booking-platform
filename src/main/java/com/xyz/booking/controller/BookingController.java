package com.xyz.booking.controller;

import com.xyz.booking.dto.Dtos;
import com.xyz.booking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;

    BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * POST /api/v1/bookings
     * Book one or more seats (single or bulk).
     */
    @PostMapping
    public ResponseEntity<Dtos.BookingResponse> book(@RequestBody Dtos.BookingRequest req) {
        return ResponseEntity.status(201).body(bookingService.bookTickets(req));
    }

    /**
     * POST /api/v1/bookings/bulk
     * Bulk booking with optional immediate confirmation.
     */
    @PostMapping("/bulk")
    public ResponseEntity<Dtos.BookingResponse> bulkBook(@RequestBody Dtos.BulkBookingRequest req) {
        return ResponseEntity.status(201).body(bookingService.bulkBook(req));
    }

    /**
     * DELETE /api/v1/bookings/{bookingRef}
     * Cancel a booking and release seats.
     */
    @DeleteMapping("/{bookingRef}")
    public ResponseEntity<Dtos.BookingResponse> cancel(@PathVariable String bookingRef) {
        return ResponseEntity.ok(bookingService.cancelBooking(bookingRef));
    }
}
