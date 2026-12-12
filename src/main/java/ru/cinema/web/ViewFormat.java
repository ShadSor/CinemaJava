package ru.cinema.web;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ViewFormat {

    public static final ViewFormat INSTANCE = new ViewFormat();

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private ViewFormat() {
    }

    public String dateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    public String money(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString() + " ₽";
    }
}
