package ru.cinema.ui.command;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.entity.Ticket;
import ru.cinema.service.HallService;
import ru.cinema.service.MovieService;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

import java.util.List;
import java.util.Optional;

abstract class BaseCommand implements Command {

    protected final ConsoleIo io;
    protected final CinemaView view;

    protected BaseCommand(ConsoleIo io, CinemaView view) {
        this.io = io;
        this.view = view;
    }

    protected Optional<Movie> chooseMovie(MovieService movieService) {
        final List<Movie> movies = movieService.getAllMovies();
        view.printMovies(movies);
        if (movies.isEmpty()) {
            return Optional.empty();
        }
        return io.choose(movies, "  Номер фильма: ");
    }

    protected Optional<Hall> chooseHall(HallService hallService) {
        final List<Hall> halls = hallService.getAllHalls();
        view.printHalls(halls);
        if (halls.isEmpty()) {
            return Optional.empty();
        }
        return io.choose(halls, "  Номер зала: ");
    }

    protected Optional<Screening> chooseScreening(ScreeningService screeningService) {
        final List<Screening> screenings = screeningService.getAllScreenings();
        view.printScreenings(screenings);
        if (screenings.isEmpty()) {
            return Optional.empty();
        }
        return io.choose(screenings, "  Номер сеанса: ");
    }

    protected Optional<Ticket> chooseTicket(TicketService ticketService, Screening screening) {
        final List<Ticket> tickets = ticketService.getTicketsOfScreening(screening.getId());
        view.printTickets(tickets);
        if (tickets.isEmpty()) {
            return Optional.empty();
        }
        return io.choose(tickets, "  Номер билета: ");
    }
}
