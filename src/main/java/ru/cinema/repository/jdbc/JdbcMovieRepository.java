package ru.cinema.repository.jdbc;

import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.exception.DatabaseException;
import ru.cinema.repository.MovieRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcMovieRepository extends JdbcRepository<Movie> implements MovieRepository {

    private static final String COLUMNS =
            "id, title, duration_minutes, genre, age_limit, created_at, updated_at";

    private static final String SQL_SAVE = """
            INSERT INTO movies (id, title, duration_minutes, genre, age_limit, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                title = EXCLUDED.title,
                duration_minutes = EXCLUDED.duration_minutes,
                genre = EXCLUDED.genre,
                age_limit = EXCLUDED.age_limit,
                updated_at = EXCLUDED.updated_at
            """;

    private static final String SQL_FIND_BY_ID =
            "SELECT " + COLUMNS + " FROM movies WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT " + COLUMNS + " FROM movies";

    private static final String SQL_FIND_BY_TITLE =
            "SELECT " + COLUMNS + " FROM movies WHERE title ILIKE ?";

    private static final String SQL_DELETE =
            "DELETE FROM movies WHERE id = ?";

    public JdbcMovieRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void save(Movie movie) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SAVE)) {
            statement.setObject(1, movie.getId());
            statement.setString(2, movie.getTitle());
            statement.setInt(3, movie.getDurationMinutes());
            statement.setString(4, movie.getGenre());
            statement.setInt(5, movie.getAgeLimit());
            statement.setObject(6, movie.getCreatedAt());
            statement.setObject(7, movie.getUpdatedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось сохранить фильм", e);
        }
    }

    @Override
    public void deleteById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось удалить фильм", e);
        }
    }

    @Override
    public Optional<Movie> findById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapMovie(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти фильм", e);
        }
    }

    @Override
    public List<Movie> findAll() {
        final List<Movie> movies = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                movies.add(mapMovie(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось получить список фильмов", e);
        }
        return movies;
    }

    @Override
    public List<Movie> findByTitleContaining(String text) {
        final List<Movie> movies = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_TITLE)) {
            statement.setString(1, "%" + text.trim() + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movies.add(mapMovie(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти фильмы", e);
        }
        return movies;
    }

    private Movie mapMovie(ResultSet resultSet) throws SQLException {
        return new Movie(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("title"),
                resultSet.getInt("duration_minutes"),
                resultSet.getString("genre"),
                resultSet.getInt("age_limit"),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getObject("updated_at", LocalDateTime.class));
    }
}
