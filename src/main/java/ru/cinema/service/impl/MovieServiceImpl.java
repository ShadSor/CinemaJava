package ru.cinema.service.impl;

import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.exception.NotFoundException;
import ru.cinema.domain.exception.ValidationException;
import ru.cinema.repository.MovieRepository;
import ru.cinema.repository.ScreeningRepository;
import ru.cinema.service.MovieService;
import ru.cinema.service.validator.MovieValidator;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class MovieServiceImpl implements MovieService {

    private final MovieRepository movies;
    private final ScreeningRepository screenings;

    public MovieServiceImpl(MovieRepository movies, ScreeningRepository screenings) {
        this.movies = movies;
        this.screenings = screenings;
    }

    @Override
    public Movie addMovie(String title, int durationMinutes, String genre, int ageLimit) {
        MovieValidator.validate(title, durationMinutes, genre, ageLimit);
        final Movie movie = new Movie(title.trim(), durationMinutes, genre.trim(), ageLimit);
        movies.save(movie);
        return movie;
    }

    @Override
    public Movie getMovie(UUID movieId) {
        return movies.findById(movieId).orElseThrow(() -> new NotFoundException("Фильм не найден"));
    }

    @Override
    public List<Movie> getAllMovies() {
        return movies.findAll().stream().sorted(byTitle()).toList();
    }

    @Override
    public List<Movie> searchMovies(String text) {
        return movies.findByTitleContaining(text).stream().sorted(byTitle()).toList();
    }

    @Override
    public void deleteMovie(UUID movieId) {
        final Movie movie = getMovie(movieId);
        if (!screenings.findByMovieId(movieId).isEmpty()) {
            throw new ValidationException(
                    "Нельзя удалить фильм «" + movie.getTitle() + "»: на него есть сеансы. Сначала отмените их");
        }
        movies.deleteById(movieId);
    }

    private static Comparator<Movie> byTitle() {
        return Comparator.comparing(Movie::getTitle, String.CASE_INSENSITIVE_ORDER);
    }
}
