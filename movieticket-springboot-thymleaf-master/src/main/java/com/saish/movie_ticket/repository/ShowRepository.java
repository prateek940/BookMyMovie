package com.saish.movie_ticket.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.saish.movie_ticket.dto.Movie;
import com.saish.movie_ticket.dto.Screen;
import com.saish.movie_ticket.dto.Show;

public interface ShowRepository extends JpaRepository<Show, Integer> {

    List<Show> findByScreenIn(List<Screen> screens);

    List<Show> findByMovieAndAvailableTrue(Movie movie);

    boolean existsByScreenAndTimingAndShowDateAndAvailableTrue(
            Screen screen,
            int timing,
            LocalDate showDate);
}