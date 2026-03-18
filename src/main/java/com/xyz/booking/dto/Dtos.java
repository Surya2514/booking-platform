package com.xyz.booking.dto;

import com.xyz.booking.model.Seat;
import com.xyz.booking.model.Show;
import com.xyz.booking.model.ShowSeat;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {
    /** Browse shows: input */
    public record ShowSearchRequest(
            Long movieId,
            String city,
            LocalDate date
    ) {}

    /** Create / Update show: input (theatre partner) */
    public record ShowRequest(
            Long movieId,
            Long screenId,
            LocalDateTime showDateTime,
            BigDecimal basePrice
    ) {}

    /** Book tickets: input */
    public record BookingRequest(
            Long showId,
            BigInteger userId,
            List<Long> seatIds        // list of ShowSeat IDs to book
    ) {}

    /** Bulk booking: input */
    public record BulkBookingRequest(
            Long showId,
            BigInteger userId,
            List<Long> seatIds,
            boolean confirmImmediately
    ) {}

    // ─── Response DTOs ────────────────────────────────────────────────────────

    public record ShowResponse(
            Long showId,
            String movieTitle,
            String theatreName,
            String city,
            String screenName,
            LocalDateTime showDateTime,
            BigDecimal basePrice,
            int availableSeats,
            Show.ShowStatus status
    ) {}

    public record SeatAvailabilityResponse(
            Long showSeatId,
            String rowLabel,
            int seatNumber,
            Seat.SeatCategory category,
            ShowSeat.SeatStatus status,
            BigDecimal price            // may vary by category
    ) {}

    public record BookingResponse(
            Long bookingId,
            String bookingReference,
            String movieTitle,
            String theatreName,
            LocalDateTime showDateTime,
            List<String> seats,         // "A1", "A2" ...
            BigDecimal totalAmount,
            BigDecimal discountAmount,
            BigDecimal finalAmount,
            String status
    ) {}

    public record PriceBreakdown(
            BigDecimal baseAmount,
            BigDecimal afternoonDiscount,   // 20% if applicable
            BigDecimal thirdTicketDiscount, // 50% on every 3rd ticket
            BigDecimal finalAmount,
            String appliedOffers
    ) {}
}
