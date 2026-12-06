package ru.cinema.service.validator;

import ru.cinema.domain.exception.ValidationException;

public final class HallValidator {

    private HallValidator() {
    }

    public static void validate(String name, int rows, int seatsPerRow) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Имя зала не может быть пустым");
        }
        if (rows <= 0) {
            throw new ValidationException("Количество рядов должно быть больше нуля");
        }
        if (seatsPerRow <= 0) {
            throw new ValidationException("В ряду должно быть минимум одно место");
        }
    }
}
