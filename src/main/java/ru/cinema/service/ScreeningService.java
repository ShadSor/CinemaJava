package ru.cinema.service;

import ru.cinema.domain.entity.Screening;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ScreeningService {

    Screening scheduleScreening(UUID movieId, UUID hallId, LocalDateTime startTime, BigDecimal price);

    Screening getScreening(UUID screeningId);

    List<Screening> getAllScreenings();

    void cancelScreening(UUID screeningId);
}
