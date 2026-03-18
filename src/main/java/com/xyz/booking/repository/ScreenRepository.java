package com.xyz.booking.repository;

import com.xyz.booking.model.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {

    // used in ShowService to validate screen exists when creating a show
    List<Screen> findByTheatreId(Long theatreId);

    // useful for looking up a screen by name within a theatre
    Optional<Screen> findByTheatreIdAndName(Long theatreId, String name);
}