package ru.cinema.service.validator;

import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.exception.ValidationException;

public final class TicketValidator {

    private TicketValidator() {
    }

    public static void validate(Screening screening, int row, int seat, String customerName) {
        if (screening == null) {
            throw new ValidationException("Билет должен относиться к сеансу");
        }
        if (!screening.getHall().hasSeat(row, seat)) {
            throw new ValidationException(
                    String.format("В зале «%s» нет места: ряд %d, место %d", screening.getHall().getName(), row, seat));
        }
        if (customerName == null || customerName.isBlank()) {
            throw new ValidationException("Имя покупателя не может быть пустым");
        }
    }
}
