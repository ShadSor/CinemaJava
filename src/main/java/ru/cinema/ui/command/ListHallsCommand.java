package ru.cinema.ui.command;

import ru.cinema.service.HallService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class ListHallsCommand extends BaseCommand {

    private final HallService hallService;

    public ListHallsCommand(HallService hallService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.hallService = hallService;
    }

    @Override
    public String title() {
        return "Показать залы";
    }

    @Override
    public void execute() {
        view.printHalls(hallService.getAllHalls());
    }
}
