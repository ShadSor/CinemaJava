package ru.cinema;

import ru.cinema.config.DatabaseConfig;
import ru.cinema.config.DatabaseMigration;
import ru.cinema.repository.HallRepository;
import ru.cinema.repository.MovieRepository;
import ru.cinema.repository.ScreeningRepository;
import ru.cinema.repository.TicketRepository;
import ru.cinema.repository.jdbc.JdbcHallRepository;
import ru.cinema.repository.jdbc.JdbcMovieRepository;
import ru.cinema.repository.jdbc.JdbcScreeningRepository;
import ru.cinema.repository.jdbc.JdbcTicketRepository;
import ru.cinema.service.HallService;
import ru.cinema.service.MovieService;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.service.impl.HallServiceImpl;
import ru.cinema.service.impl.MovieServiceImpl;
import ru.cinema.service.impl.ScreeningServiceImpl;
import ru.cinema.service.impl.TicketServiceImpl;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;
import ru.cinema.ui.Menu;
import ru.cinema.ui.MenuSection;
import ru.cinema.ui.command.AddHallCommand;
import ru.cinema.ui.command.AddMovieCommand;
import ru.cinema.ui.command.CancelScreeningCommand;
import ru.cinema.ui.command.DeleteHallCommand;
import ru.cinema.ui.command.DeleteMovieCommand;
import ru.cinema.ui.command.ListHallsCommand;
import ru.cinema.ui.command.ListMoviesCommand;
import ru.cinema.ui.command.ListScreeningsCommand;
import ru.cinema.ui.command.ListTicketsCommand;
import ru.cinema.ui.command.RefundTicketCommand;
import ru.cinema.ui.command.ScheduleScreeningCommand;
import ru.cinema.ui.command.SearchMoviesCommand;
import ru.cinema.ui.command.SearchTicketsCommand;
import ru.cinema.ui.command.SellTicketCommand;
import ru.cinema.ui.command.ShowSeatsCommand;
import ru.cinema.web.WebApp;

import javax.sql.DataSource;
import java.time.Clock;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        if (hasFlag(args, "--web")) {
            WebApp.start(readPort(args));
            return;
        }

        final DataSource dataSource;
        try {
            dataSource = DatabaseConfig.createDataSource();
            DatabaseMigration.migrate(dataSource);
        } catch (RuntimeException e) {
            System.out.println("Не удалось подключиться к базе данных.");
            System.out.println("Проверьте, что PostgreSQL запущен: docker compose up -d db");
            return;
        }

        final MovieRepository movies = new JdbcMovieRepository(dataSource);
        final HallRepository halls = new JdbcHallRepository(dataSource);
        final ScreeningRepository screenings = new JdbcScreeningRepository(dataSource, movies, halls);
        final TicketRepository tickets = new JdbcTicketRepository(dataSource, screenings);

        final Clock clock = Clock.systemDefaultZone();
        final MovieService movieService = new MovieServiceImpl(movies, screenings);
        final HallService hallService = new HallServiceImpl(halls, screenings);
        final ScreeningService screeningService =
                new ScreeningServiceImpl(screenings, tickets, movieService, hallService, clock);
        final TicketService ticketService = new TicketServiceImpl(tickets, screeningService, clock);

        if (!hasFlag(args, "--empty") && movies.findAll().isEmpty() && halls.findAll().isEmpty()) {
            DemoData.fill(movieService, hallService, screeningService, ticketService, clock);
        }

        final ConsoleIo io = new ConsoleIo(new Scanner(System.in));
        final CinemaView view = new CinemaView(io);
        final List<MenuSection> sections = List.of(
                new MenuSection("Фильмы", List.of(
                        new ListMoviesCommand(movieService, io, view),
                        new AddMovieCommand(movieService, io, view),
                        new SearchMoviesCommand(movieService, io, view),
                        new DeleteMovieCommand(movieService, io, view))),
                new MenuSection("Залы", List.of(
                        new ListHallsCommand(hallService, io, view),
                        new AddHallCommand(hallService, io, view),
                        new DeleteHallCommand(hallService, io, view))),
                new MenuSection("Сеансы", List.of(
                        new ListScreeningsCommand(screeningService, io, view),
                        new ScheduleScreeningCommand(movieService, hallService, screeningService, io, view),
                        new CancelScreeningCommand(screeningService, io, view),
                        new ShowSeatsCommand(screeningService, ticketService, io, view))),
                new MenuSection("Билеты", List.of(
                        new SellTicketCommand(screeningService, ticketService, io, view),
                        new RefundTicketCommand(screeningService, ticketService, io, view),
                        new ListTicketsCommand(screeningService, ticketService, io, view),
                        new SearchTicketsCommand(ticketService, io, view))));
        new Menu(io, sections).run();
    }

    private static boolean hasFlag(String[] args, String flag) {
        for (String arg : args) {
            if (arg.equals(flag)) {
                return true;
            }
        }
        return false;
    }

    private static int readPort(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("--port=")) {
                return Integer.parseInt(arg.substring("--port=".length()));
            }
        }
        return 8080;
    }
}
