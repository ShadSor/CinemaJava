package ru.cinema.ui.command;

import ru.cinema.service.HallService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class DeleteHallCommand extends BaseCommand {

    private final HallService hallService;

    public DeleteHallCommand(HallService hallService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.hallService = hallService;
    }

    @Override
    public String title() {
        return "Удалить зал";
    }

    @Override
    public void execute() {
        chooseHall(hallService).ifPresent(hall -> {
            if (io.confirm("  Удалить зал «" + hall.getName() + "»?")) {
                hallService.deleteHall(hall.getId());
                io.println("  Зал удалён.");
            } else {
                io.println("  Удаление отменено.");
            }
        });
    }
}
