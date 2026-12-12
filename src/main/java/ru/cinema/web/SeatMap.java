package ru.cinema.web;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.entity.Ticket;

import java.util.List;

public class SeatMap {

    private final int rows;
    private final int seatsPerRow;
    private final boolean[][] taken;

    public SeatMap(Hall hall, List<Ticket> tickets) {
        this.rows = hall.getRows();
        this.seatsPerRow = hall.getSeatsPerRow();
        this.taken = new boolean[rows][seatsPerRow];
        for (Ticket ticket : tickets) {
            if (ticket.getRow() >= 1 && ticket.getRow() <= rows
                    && ticket.getSeat() >= 1 && ticket.getSeat() <= seatsPerRow) {
                taken[ticket.getRow() - 1][ticket.getSeat() - 1] = true;
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public boolean isTaken(int row, int seat) {
        return taken[row - 1][seat - 1];
    }
}
