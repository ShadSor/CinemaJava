package ru.cinema.ui.command;

import ru.cinema.service.MovieService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class ListMoviesCommand extends BaseCommand {

    private final MovieService movieService;

    public ListMoviesCommand(MovieService movieService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.movieService = movieService;
    }

    @Override
    public String title() {
        return "Показать фильмы";
    }

    @Override
    public void execute() {
        view.printMovies(movieService.getAllMovies());
    }
}
