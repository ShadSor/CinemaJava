package ru.cinema.service.impl;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.exception.NotFoundException;
import ru.cinema.domain.exception.ValidationException;
import ru.cinema.repository.ScreeningRepository;
import ru.cinema.repository.TicketRepository;
import ru.cinema.service.HallService;
import ru.cinema.service.MovieService;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.validator.ScreeningValidator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class ScreeningServiceImpl implements ScreeningService {

    private final ScreeningRepository screenings;
    private final TicketRepository tickets;
    private final MovieService movieService;
    private final HallService hallService;
    private final Clock clock;

    public ScreeningServiceImpl(
            ScreeningRepository screenings,
            TicketRepository tickets,
            MovieService movieService,
            HallService hallService,
            Clock clock) {
        this.screenings = screenings;
        this.tickets = tickets;
        this.movieService = movieService;
        this.hallService = hallService;
        this.clock = clock;
    }

    @Override
    public Screening scheduleScreening(UUID movieId, UUID hallId, LocalDateTime startTime, BigDecimal price) {
        final Movie movie = movieService.getMovie(movieId);
        final Hall hall = hallService.getHall(hallId);
        ScreeningValidator.validate(movie, hall, startTime, price);

        final Screening screening = new Screening(movie, hall, startTime, price);
        if (screening.hasStarted(LocalDateTime.now(clock))) {
            throw new ValidationException("Нельзя назначить сеанс на время, которое уже прошло");
        }
        screenings.findByHallId(hallId).stream()
                .filter(screening::overlapsWith)
                .findFirst()
                .ifPresent(existing -> {
                    throw new ValidationException(String.format(
                            "В зале «%s» в это время идёт «%s» (%s – %s)",
                            existing.getHall().getName(),
                            existing.getMovie().getTitle(),
                            existing.getStartTime().toLocalTime(),
                            existing.getEndTime().toLocalTime()));
                });
        screenings.save(screening);
        return screening;
    }

    @Override
    public Screening getScreening(UUID screeningId) {
        return screenings.findById(screeningId).orElseThrow(() -> new NotFoundException("Сеанс не найден"));
    }

    @Override
    public List<Screening> getAllScreenings() {
        return screenings.findAll().stream()
                .sorted(Comparator.comparing(Screening::getStartTime))
                .toList();
    }

    @Override
    public void cancelScreening(UUID screeningId) {
        getScreening(screeningId);
        if (!tickets.findByScreeningId(screeningId).isEmpty()) {
            throw new ValidationException("Нельзя отменить сеанс: на него уже проданы билеты. Сначала верните их");
        }
        screenings.deleteById(screeningId);
    }
}
