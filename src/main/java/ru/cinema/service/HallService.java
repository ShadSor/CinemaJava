package ru.cinema.service;

import ru.cinema.domain.entity.Hall;

import java.util.List;
import java.util.UUID;

public interface HallService {

    Hall addHall(String name, int rows, int seatsPerRow);

    Hall getHall(UUID hallId);

    List<Hall> getAllHalls();

    void deleteHall(UUID hallId);
}
