package ru.cinema.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class Movie extends AbstractEntity<UUID> {

    private String title;
    private int durationMinutes;
    private String genre;
    private int ageLimit;

    public Movie(String title, int durationMinutes, String genre, int ageLimit) {
        this(UUID.randomUUID(), title, durationMinutes, genre, ageLimit);
    }

    public Movie(UUID id, String title, int durationMinutes, String genre, int ageLimit) {
        super(id);
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.genre = genre;
        this.ageLimit = ageLimit;
    }

    public Movie(
            UUID id,
            String title,
            int durationMinutes,
            String genre,
            int ageLimit,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        super(id, createdAt, updatedAt);
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.genre = genre;
        this.ageLimit = ageLimit;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getGenre() {
        return genre;
    }

    public int getAgeLimit() {
        return ageLimit;
    }

    public void setTitle(String title) {
        this.title = title;
        this.markAsUpdated();
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
        this.markAsUpdated();
    }

    public void setGenre(String genre) {
        this.genre = genre;
        this.markAsUpdated();
    }

    public void setAgeLimit(int ageLimit) {
        this.ageLimit = ageLimit;
        this.markAsUpdated();
    }

    public boolean isAllowedFor(int age) {
        return age >= ageLimit;
    }

    @Override
    public String toString() {
        return String.format("%s, %d мин, %s, %d+", title, durationMinutes, genre, ageLimit);
    }
}
