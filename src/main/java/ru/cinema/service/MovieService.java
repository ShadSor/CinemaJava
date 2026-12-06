package ru.cinema.service;

import ru.cinema.domain.entity.Movie;

import java.util.List;
import java.util.UUID;

public interface MovieService {

    Movie addMovie(String title, int durationMinutes, String genre, int ageLimit);

    Movie getMovie(UUID movieId);

    List<Movie> getAllMovies();

    List<Movie> searchMovies(String text);

    void deleteMovie(UUID movieId);
}
