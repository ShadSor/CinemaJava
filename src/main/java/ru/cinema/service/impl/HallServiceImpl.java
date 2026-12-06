package ru.cinema.service.impl;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.exception.NotFoundException;
import ru.cinema.domain.exception.ValidationException;
import ru.cinema.repository.HallRepository;
import ru.cinema.repository.ScreeningRepository;
import ru.cinema.service.HallService;
import ru.cinema.service.validator.HallValidator;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class HallServiceImpl implements HallService {

    private final HallRepository halls;
    private final ScreeningRepository screenings;

    public HallServiceImpl(HallRepository halls, ScreeningRepository screenings) {
        this.halls = halls;
        this.screenings = screenings;
    }

    @Override
    public Hall addHall(String name, int rows, int seatsPerRow) {
        HallValidator.validate(name, rows, seatsPerRow);
        final String cleanName = name.trim();
        if (halls.findByName(cleanName).isPresent()) {
            throw new ValidationException("Зал с названием «" + cleanName + "» уже есть");
        }
        final Hall hall = new Hall(cleanName, rows, seatsPerRow);
        halls.save(hall);
        return hall;
    }

    @Override
    public Hall getHall(UUID hallId) {
        return halls.findById(hallId).orElseThrow(() -> new NotFoundException("Зал не найден"));
    }

    @Override
    public List<Hall> getAllHalls() {
        return halls.findAll().stream()
                .sorted(Comparator.comparing(Hall::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public void deleteHall(UUID hallId) {
        final Hall hall = getHall(hallId);
        if (!screenings.findByHallId(hallId).isEmpty()) {
            throw new ValidationException(
                    "Нельзя удалить зал «" + hall.getName() + "»: в нём запланированы сеансы. Сначала отмените их");
        }
        halls.deleteById(hallId);
    }
}
