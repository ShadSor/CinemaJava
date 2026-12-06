package ru.cinema.ui.command;

import ru.cinema.service.MovieService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class SearchMoviesCommand extends BaseCommand {

    private final MovieService movieService;

    public SearchMoviesCommand(MovieService movieService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.movieService = movieService;
    }

    @Override
    public String title() {
        return "Найти фильм по названию";
    }

    @Override
    public void execute() {
        final String text = io.readNonBlank("  Часть названия: ");
        view.printMovies(movieService.searchMovies(text));
    }
}
