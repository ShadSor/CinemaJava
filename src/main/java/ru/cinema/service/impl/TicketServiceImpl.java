package ru.cinema.service.impl;

import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.entity.Ticket;
import ru.cinema.domain.exception.NotFoundException;
import ru.cinema.domain.exception.ValidationException;
import ru.cinema.repository.TicketRepository;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.service.validator.TicketValidator;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class TicketServiceImpl implements TicketService {

    private final TicketRepository tickets;
    private final ScreeningService screeningService;
    private final Clock clock;

    public TicketServiceImpl(TicketRepository tickets, ScreeningService screeningService, Clock clock) {
        this.tickets = tickets;
        this.screeningService = screeningService;
        this.clock = clock;
    }

    @Override
    public Ticket sellTicket(UUID screeningId, int row, int seat, String customerName, int customerAge) {
        final Screening screening = screeningService.getScreening(screeningId);
        final Movie movie = screening.getMovie();
        if (screening.hasStarted(LocalDateTime.now(clock))) {
            throw new ValidationException("Сеанс уже начался, продажа билетов закрыта");
        }
        if (!movie.isAllowedFor(customerAge)) {
            throw new ValidationException(String.format(
                    "Фильм «%s» с ограничением %d+, продать билет покупателю %d лет нельзя",
                    movie.getTitle(), movie.getAgeLimit(), customerAge));
        }
        TicketValidator.validate(screening, row, seat, customerName);
        final boolean taken = tickets.findByScreeningId(screeningId).stream().anyMatch(t -> t.isForSeat(row, seat));
        if (taken) {
            throw new ValidationException(String.format("Место %d в ряду %d уже занято", seat, row));
        }
        final Ticket ticket = new Ticket(screening, row, seat, customerName.trim());
        tickets.save(ticket);
        return ticket;
    }

    @Override
    public void refundTicket(UUID ticketId) {
        final Ticket ticket = tickets.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Билет не найден"));
        if (ticket.getScreening().hasStarted(LocalDateTime.now(clock))) {
            throw new ValidationException("Сеанс уже начался, вернуть билет нельзя");
        }
        tickets.deleteById(ticketId);
    }

    @Override
    public List<Ticket> getAllTickets() {
        return tickets.findAll().stream()
                .sorted(Comparator.comparing((Ticket ticket) -> ticket.getScreening().getStartTime())
                        .thenComparingInt(Ticket::getRow)
                        .thenComparingInt(Ticket::getSeat))
                .toList();
    }

    @Override
    public List<Ticket> getTicketsOfScreening(UUID screeningId) {
        screeningService.getScreening(screeningId);
        return tickets.findByScreeningId(screeningId).stream()
                .sorted(Comparator.comparingInt(Ticket::getRow).thenComparingInt(Ticket::getSeat))
                .toList();
    }

    @Override
    public List<Ticket> searchTicketsByCustomer(String name) {
        return tickets.findByCustomerName(name);
    }
}
