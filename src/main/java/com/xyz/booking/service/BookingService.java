package com.xyz.booking.service;

import com.xyz.booking.dto.Dtos;
import com.xyz.booking.exception.ResourceNotFoundException;
import com.xyz.booking.exception.SeatNotAvailableException;
import com.xyz.booking.model.Booking;
import com.xyz.booking.model.Show;
import com.xyz.booking.model.ShowSeat;
import com.xyz.booking.pricing.PricingEngine;
import com.xyz.booking.repository.BookingRepository;
import com.xyz.booking.repository.ShowRepository;
import com.xyz.booking.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PricingEngine pricingEngine;

    private static final AtomicLong REF_COUNTER = new AtomicLong(1000);

    public BookingService(BookingRepository bookingRepository, ShowRepository showRepository, ShowSeatRepository showSeatRepository, PricingEngine pricingEngine) {
        this.bookingRepository = bookingRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.pricingEngine = pricingEngine;
    }

    @Transactional
    public Dtos.BookingResponse bookTickets(Dtos.BookingRequest req) {
        Show show = showRepository.findById(req.showId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + req.showId()));

        if (show.getStatus() != Show.ShowStatus.ACTIVE
                && show.getStatus() != Show.ShowStatus.SCHEDULED) {
            throw new IllegalStateException("Show is not bookable. Status: " + show.getStatus());
        }

        // Pessimistic lock: prevents concurrent booking of same seats
        List<ShowSeat> lockedSeats = showSeatRepository.findByIdsWithLock(req.seatIds());

        if (lockedSeats.size() != req.seatIds().size()) {
            throw new ResourceNotFoundException("One or more selected seats not found.");
        }

        // Validate all seats are still available
        List<ShowSeat> unavailable = lockedSeats.stream()
                .filter(ss -> ss.getStatus() != ShowSeat.SeatStatus.AVAILABLE)
                .collect(Collectors.toList());

        if (!unavailable.isEmpty()) {
            String seats = unavailable.stream()
                    .map(ss -> ss.getSeat().getRowLabel() + ss.getSeat().getSeatNumber())
                    .collect(Collectors.joining(", "));
            throw new SeatNotAvailableException("Seats already taken: " + seats);
        }

        // Calculate pricing with offers
        int ticketCount = lockedSeats.size();
        Dtos.PriceBreakdown breakdown = pricingEngine.calculate(show, ticketCount);

        // Create booking record
        Booking booking = new Booking();
        booking.setBookingReference(generateRef());
        booking.setUserId(req.userId());
        booking.setShow(show);
        booking.setTotalAmount(breakdown.baseAmount());
        booking.setDiscountAmount(breakdown.afternoonDiscount().add(breakdown.thirdTicketDiscount()));
        booking.setFinalAmount(breakdown.finalAmount());
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // Mark seats as BOOKED
        lockedSeats.forEach(ss -> {
            ss.setStatus(ShowSeat.SeatStatus.BOOKED);
            ss.setBooking(booking);
        });
        showSeatRepository.saveAll(lockedSeats);

        // Update available seats count on show
        show.setAvailableSeats(show.getAvailableSeats() - ticketCount);
        showRepository.save(show);

        return toBookingResponse(booking, lockedSeats);
    }

    // ─── Bulk booking ─────────────────────────────────────────────────────────

    @Transactional
    public Dtos.BookingResponse bulkBook(Dtos.BulkBookingRequest req) {
        // Reuse same logic — single transaction covers all seats atomically
        return bookTickets(new Dtos.BookingRequest(req.showId(), req.userId(), req.seatIds()));
    }

    // ─── Cancellation ─────────────────────────────────────────────────────────

    @Transactional
    public Dtos.BookingResponse cancelBooking(String bookingRef) {
        Booking booking = bookingRepository.findByBookingReference(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingRef));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking already cancelled.");
        }

        Show show = booking.getShow();

        // Release seats back to AVAILABLE
        List<ShowSeat> bookedSeats = showSeatRepository.findByIdsWithLock(
                booking.getSeats().stream().map(ShowSeat::getId).collect(Collectors.toList())
        );
        bookedSeats.forEach(ss -> {
            ss.setStatus(ShowSeat.SeatStatus.AVAILABLE);
            ss.setBooking(null);
        });
        showSeatRepository.saveAll(bookedSeats);

        show.setAvailableSeats(show.getAvailableSeats() + bookedSeats.size());
        showRepository.save(show);

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // In real system: publish RefundEvent to Kafka → Payment Service handles refund
        return toBookingResponse(booking, bookedSeats);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String generateRef() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "BMS-" + date + "-" + REF_COUNTER.getAndIncrement();
    }

    private Dtos.BookingResponse toBookingResponse(Booking booking, List<ShowSeat> seats) {
        List<String> seatLabels = seats.stream()
                .map(ss -> ss.getSeat().getRowLabel() + ss.getSeat().getSeatNumber())
                .collect(Collectors.toList());

        Show show = booking.getShow();
        return new Dtos.BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                show.getMovie().getTitle(),
                show.getScreen().getTheatre().getName(),
                show.getShowDateTime(),
                seatLabels,
                booking.getTotalAmount(),
                booking.getDiscountAmount(),
                booking.getFinalAmount(),
                booking.getStatus().name()
        );
    }
}
