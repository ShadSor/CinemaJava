package ru.cinema.ui.command;

import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class ListTicketsCommand extends BaseCommand {

    private final ScreeningService screeningService;
    private final TicketService ticketService;

    public ListTicketsCommand(
            ScreeningService screeningService, TicketService ticketService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.screeningService = screeningService;
        this.ticketService = ticketService;
    }

    @Override
    public String title() {
        return "Билеты на сеанс";
    }

    @Override
    public void execute() {
        chooseScreening(screeningService).ifPresent(screening -> {
            io.println();
            view.printTickets(ticketService.getTicketsOfScreening(screening.getId()));
        });
    }
}
