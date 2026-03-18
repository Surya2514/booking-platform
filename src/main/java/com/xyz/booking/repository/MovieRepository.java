package com.xyz.booking.repository;

import com.xyz.booking.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatusAndLanguage(Movie.MovieStatus status, String language);
    List<Movie> findByStatusAndGenre(Movie.MovieStatus status, String genre);
}
