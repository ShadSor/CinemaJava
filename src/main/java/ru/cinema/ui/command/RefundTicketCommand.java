package ru.cinema.ui.command;

import ru.cinema.domain.entity.Screening;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

import java.util.Optional;

public class RefundTicketCommand extends BaseCommand {

    private final ScreeningService screeningService;
    private final TicketService ticketService;

    public RefundTicketCommand(
            ScreeningService screeningService, TicketService ticketService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.screeningService = screeningService;
        this.ticketService = ticketService;
    }

    @Override
    public String title() {
        return "Вернуть билет";
    }

    @Override
    public void execute() {
        final Optional<Screening> screening = chooseScreening(screeningService);
        if (screening.isEmpty()) {
            return;
        }
        io.println();
        chooseTicket(ticketService, screening.get()).ifPresent(ticket -> {
            if (io.confirm("  Вернуть билет «" + ticket + "»?")) {
                ticketService.refundTicket(ticket.getId());
                io.println("  Билет возвращён, к возврату: " + view.money(ticket.getPrice()));
            } else {
                io.println("  Возврат отменён.");
            }
        });
    }
}
