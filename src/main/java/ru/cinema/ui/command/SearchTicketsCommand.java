package ru.cinema.ui.command;

import ru.cinema.service.TicketService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class SearchTicketsCommand extends BaseCommand {

    private final TicketService ticketService;

    public SearchTicketsCommand(TicketService ticketService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.ticketService = ticketService;
    }

    @Override
    public String title() {
        return "Найти билеты по имени покупателя";
    }

    @Override
    public void execute() {
        final String name = io.readNonBlank("  Имя покупателя: ");
        view.printTickets(ticketService.searchTicketsByCustomer(name));
    }
}
