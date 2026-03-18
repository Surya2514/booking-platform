package com.xyz.booking.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;
    private String language;
    private String genre;
    private Integer durationMinutes;
    private String description;
    private String posterUrl;

    @Enumerated(EnumType.STRING)
    private MovieStatus status;

    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;


    public enum MovieStatus {NOW_SHOWING, COMING_SOON, ENDED};

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
