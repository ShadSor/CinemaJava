package ru.cinema.service.validator;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class ScreeningValidator {

    private ScreeningValidator() {
    }

    public static void validate(Movie movie, Hall hall, LocalDateTime startTime, BigDecimal price) {
        if (movie == null) {
            throw new ValidationException("У сеанса должен быть фильм");
        }
        if (hall == null) {
            throw new ValidationException("У сеанса должен быть зал");
        }
        if (startTime == null) {
            throw new ValidationException("У сеанса должно быть время начала");
        }
        if (price == null || price.signum() < 0) {
            throw new ValidationException("Цена билета не может быть отрицательной");
        }
    }
}
