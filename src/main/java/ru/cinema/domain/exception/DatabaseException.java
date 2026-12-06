package ru.cinema.domain.exception;

public class DatabaseException extends CinemaException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
