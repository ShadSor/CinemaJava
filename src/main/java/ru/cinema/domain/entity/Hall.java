package ru.cinema.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class Hall extends AbstractEntity<UUID> {

    private String name;
    private int rows;
    private int seatsPerRow;

    public Hall(UUID id, String name, int rows, int seatsPerRow) {
        super(id);
        this.name = name;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
    }

    public Hall(String name, int rows, int seatsPerRow) {
        this(UUID.randomUUID(), name, rows, seatsPerRow);
    }

    public Hall(UUID uuid, LocalDateTime createdAt, LocalDateTime updatedAt, String name, int rows, int seatsPerRow) {
        super(uuid, createdAt, updatedAt);
        this.name = name;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
    }

    public String getName() {
        return name;
    }

    public int getRows() {
        return rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public int capacity() {
        return rows * seatsPerRow;
    }

    public boolean hasSeat(int row, int seat) {
        return row >= 1 && row <= rows && seat >= 1 && seat <= seatsPerRow;
    }

    @Override
    public String toString() {
        return String.format("%s, %d мест (%d рядов по %d)", name, capacity(), rows, seatsPerRow);
    }
}
