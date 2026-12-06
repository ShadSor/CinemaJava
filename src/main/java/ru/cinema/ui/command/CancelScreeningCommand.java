package ru.cinema.ui.command;

import ru.cinema.service.ScreeningService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class CancelScreeningCommand extends BaseCommand {

    private final ScreeningService screeningService;

    public CancelScreeningCommand(ScreeningService screeningService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.screeningService = screeningService;
    }

    @Override
    public String title() {
        return "Отменить сеанс";
    }

    @Override
    public void execute() {
        chooseScreening(screeningService).ifPresent(screening -> {
            if (io.confirm("  Отменить сеанс «" + screening + "»?")) {
                screeningService.cancelScreening(screening.getId());
                io.println("  Сеанс отменён.");
            } else {
                io.println("  Отмена не выполнена.");
            }
        });
    }
}
