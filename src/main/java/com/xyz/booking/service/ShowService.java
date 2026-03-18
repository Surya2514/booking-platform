package com.xyz.booking.service;

import com.xyz.booking.dto.Dtos;
import com.xyz.booking.model.Show;
import com.xyz.booking.repository.MovieRepository;
import com.xyz.booking.repository.ScreenRepository;
import com.xyz.booking.repository.ShowRepository;
import com.xyz.booking.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowService(ShowRepository showRepository,
                       MovieRepository movieRepository,
                       ScreenRepository screenRepository,
                       ShowSeatRepository showSeatRepository) {
        this.showRepository     = showRepository;
        this.movieRepository    = movieRepository;
        this.screenRepository   = screenRepository;
        this.showSeatRepository = showSeatRepository;
    }

    // ─── READ: browse shows ───────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Dtos.ShowResponse> browseShows(Dtos.ShowSearchRequest req) {
        LocalDateTime startOfDay = req.date().atStartOfDay();
        LocalDateTime endOfDay   = req.date().plusDays(1).atStartOfDay();

        return showRepository
                .findShowsByMovieCityAndDate(req.movieId(), req.city(), startOfDay, endOfDay)
                .stream()
                .map(this::toShowResponse)
                .collect(Collectors.toList());
    }

    private Dtos.ShowResponse toShowResponse(Show show) {
        return new Dtos.ShowResponse(
                show.getId(),
                show.getMovie().getTitle(),
                show.getScreen().getTheatre().getName(),
                show.getScreen().getTheatre().getCity(),
                show.getScreen().getName(),
                show.getShowDateTime(),
                show.getBasePrice(),
                show.getAvailableSeats(),
                show.getStatus()
        );
    }

    // ─── READ: seat availability for a show ───────────────────────────────────

    @Transactional(readOnly = true)
    public List<Dtos.SeatAvailabilityResponse> getAvailableSeats(Long showId) {
        return showSeatRepository.findByShowId(showId)
                .stream()
                .map(ss -> new Dtos.SeatAvailabilityResponse(
                        ss.getId(),
                        ss.getSeat().getRowLabel(),
                        ss.getSeat().getSeatNumber(),
                        ss.getSeat().getCategory(),
                        ss.getStatus(),
                        ss.getShow().getBasePrice()
                ))
                .collect(Collectors.toList());
    }
}
