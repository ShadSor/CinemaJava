package ru.cinema.ui.command;

import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class ShowSeatsCommand extends BaseCommand {

    private final ScreeningService screeningService;
    private final TicketService ticketService;

    public ShowSeatsCommand(
            ScreeningService screeningService, TicketService ticketService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.screeningService = screeningService;
        this.ticketService = ticketService;
    }

    @Override
    public String title() {
        return "Схема мест на сеансе";
    }

    @Override
    public void execute() {
        chooseScreening(screeningService).ifPresent(screening -> {
            io.println();
            view.printSeatMap(screening, ticketService.getTicketsOfScreening(screening.getId()));
        });
    }
}
