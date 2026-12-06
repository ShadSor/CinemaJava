package ru.cinema;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.entity.Screening;
import ru.cinema.service.HallService;
import ru.cinema.service.MovieService;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class DemoData {

    private DemoData() {
    }

    public static void fill(
            MovieService movieService,
            HallService hallService,
            ScreeningService screeningService,
            TicketService ticketService,
            Clock clock) {
        final Movie interstellar = movieService.addMovie("Интерстеллар", 169, "Фантастика", 12);
        final Movie brother = movieService.addMovie("Брат", 100, "Драма", 16);
        final Movie cheburashka = movieService.addMovie("Чебурашка", 113, "Семейный", 0);
        movieService.addMovie("Остров проклятых", 138, "Триллер", 18);

        final Hall red = hallService.addHall("Красный", 6, 10);
        final Hall blue = hallService.addHall("Синий", 4, 8);

        final LocalDate tomorrow = LocalDate.now(clock).plusDays(1);
        final Screening first = screeningService.scheduleScreening(
                interstellar.getId(), red.getId(), at(tomorrow, 12, 0), new BigDecimal("450"));
        screeningService.scheduleScreening(brother.getId(), red.getId(), at(tomorrow, 19, 30), new BigDecimal("400"));
        screeningService.scheduleScreening(
                cheburashka.getId(), blue.getId(), at(tomorrow, 11, 0), new BigDecimal("300"));

        ticketService.sellTicket(first.getId(), 3, 5, "Иван Петров", 25);
        ticketService.sellTicket(first.getId(), 3, 6, "Мария Петрова", 24);
    }

    private static LocalDateTime at(LocalDate date, int hour, int minute) {
        return LocalDateTime.of(date, LocalTime.of(hour, minute));
    }
}
