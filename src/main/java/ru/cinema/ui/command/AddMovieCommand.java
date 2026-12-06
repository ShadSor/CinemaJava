package ru.cinema.ui.command;

import ru.cinema.domain.entity.Movie;
import ru.cinema.service.MovieService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class AddMovieCommand extends BaseCommand {

    private final MovieService movieService;

    public AddMovieCommand(MovieService movieService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.movieService = movieService;
    }

    @Override
    public String title() {
        return "Добавить фильм";
    }

    @Override
    public void execute() {
        final String title = io.readNonBlank("  Название: ");
        final String genre = io.readNonBlank("  Жанр: ");
        final int duration = io.readInt("  Длительность, минут: ");
        final int ageLimit = io.readInt("  Возрастное ограничение (0, 6, 12, 16, 18): ");
        final Movie movie = movieService.addMovie(title, duration, genre, ageLimit);
        io.println("  Фильм добавлен: " + movie);
    }
}
