package ru.cinema.ui.command;

import ru.cinema.service.ScreeningService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class ListScreeningsCommand extends BaseCommand {

    private final ScreeningService screeningService;

    public ListScreeningsCommand(ScreeningService screeningService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.screeningService = screeningService;
    }

    @Override
    public String title() {
        return "Показать сеансы";
    }

    @Override
    public void execute() {
        view.printScreenings(screeningService.getAllScreenings());
    }
}
