package ru.cinema.ui.command;

import ru.cinema.domain.entity.Hall;
import ru.cinema.service.HallService;
import ru.cinema.ui.CinemaView;
import ru.cinema.ui.ConsoleIo;

public class AddHallCommand extends BaseCommand {

    private final HallService hallService;

    public AddHallCommand(HallService hallService, ConsoleIo io, CinemaView view) {
        super(io, view);
        this.hallService = hallService;
    }

    @Override
    public String title() {
        return "Добавить зал";
    }

    @Override
    public void execute() {
        final String name = io.readNonBlank("  Название зала: ");
        final int rows = io.readInt("  Количество рядов: ");
        final int seatsPerRow = io.readInt("  Мест в ряду: ");
        final Hall hall = hallService.addHall(name, rows, seatsPerRow);
        io.println("  Зал добавлен: " + hall);
    }
}
