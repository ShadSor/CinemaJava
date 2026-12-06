package ru.cinema.service.validator;

import ru.cinema.domain.exception.ValidationException;

public final class MovieValidator {

    private MovieValidator() {
    }

    public static void validate(String title, int durationMinutes, String genre, int ageLimit) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Название фильма не может быть пустым");
        }
        if (durationMinutes <= 0) {
            throw new ValidationException("Длительность фильма должна быть больше нуля");
        }
        if (genre == null || genre.isBlank()) {
            throw new ValidationException("У фильма должен быть жанр");
        }
        if (ageLimit < 0) {
            throw new ValidationException("Ограничение по возрасту не может быть отрицательным");
        }
    }
}
