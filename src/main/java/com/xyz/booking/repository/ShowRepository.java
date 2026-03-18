package com.xyz.booking.repository;

import com.xyz.booking.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    @Query("""
        SELECT s FROM Show s
        JOIN FETCH s.movie m
        JOIN FETCH s.screen sc
        JOIN FETCH sc.theatre t
        WHERE m.id = :movieId
          AND t.city = :city
          AND s.showDateTime >= :startOfDay
          AND s.showDateTime < :endOfDay
        ORDER BY s.showDateTime ASC
        """)
    List<Show> findShowsByMovieCityAndDate(
            @Param("movieId")    Long movieId,
            @Param("city")       String city,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay")   LocalDateTime endOfDay
    );

    @Query("SELECT s FROM Show s WHERE s.screen.id = :screenId AND s.showDateTime >= :from ORDER BY s.showDateTime")
    List<Show> findByScreenIdAndDateFrom(@Param("screenId") Long screenId, @Param("from") LocalDateTime from);
}
