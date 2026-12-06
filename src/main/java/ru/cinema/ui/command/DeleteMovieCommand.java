package ru.cinema.ui.command;

import ru.cinema.service.MovieService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class DeleteMovieCommand extends BaseCommand {

    private final MovieService movieService;

    public DeleteMovieCommand(MovieService movieService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.movieService = movieService;
    }

    @Override
    public String title() {
        return "Удалить фильм";
    }

    @Override
    public void execute() {
        chooseMovie(movieService).ifPresent(movie -> {
            if (io.confirm("  Удалить фильм «" + movie.getTitle() + "»?")) {
                movieService.deleteMovie(movie.getId());
                io.println("  Фильм удалён.");
            } else {
                io.println("  Удаление отменено.");
            }
        });
    }
}
