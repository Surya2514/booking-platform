package com.xyz.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "shows",
        indexes = {
                @Index(name = "idx_show_movie_date", columnList = "movie_id, show_date_time"),
                @Index(name = "idx_show_screen", columnList = "screen_id")
            }
        )
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(nullable = false)
    private LocalDateTime showDateTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ShowStatus status;

    @Column(nullable = false)
    private Integer availableSeats;

    public boolean isAfterNoonShow() {
        int hour = showDateTime.getHour();
        return hour>=12 && hour<18;
    }

    public enum ShowStatus {SCHEDULED, ACTIVE, CANCELLED, COMPLETED};
}
