package ru.cinema.repository.jdbc;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.entity.Movie;
import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.exception.DatabaseException;
import ru.cinema.domain.exception.NotFoundException;
import ru.cinema.repository.HallRepository;
import ru.cinema.repository.MovieRepository;
import ru.cinema.repository.ScreeningRepository;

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

public class JdbcScreeningRepository extends JdbcRepository<Screening> implements ScreeningRepository {

    private static final String COLUMNS =
            "id, movie_id, hall_id, start_time, price, created_at, updated_at";

    private static final String SQL_SAVE = """
            INSERT INTO screenings (id, movie_id, hall_id, start_time, price, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                movie_id = EXCLUDED.movie_id,
                hall_id = EXCLUDED.hall_id,
                start_time = EXCLUDED.start_time,
                price = EXCLUDED.price,
                updated_at = EXCLUDED.updated_at
            """;

    private static final String SQL_FIND_BY_ID =
            "SELECT " + COLUMNS + " FROM screenings WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT " + COLUMNS + " FROM screenings";

    private static final String SQL_FIND_BY_MOVIE =
            "SELECT " + COLUMNS + " FROM screenings WHERE movie_id = ?";

    private static final String SQL_FIND_BY_HALL =
            "SELECT " + COLUMNS + " FROM screenings WHERE hall_id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM screenings WHERE id = ?";

    private final MovieRepository movies;
    private final HallRepository halls;

    public JdbcScreeningRepository(DataSource dataSource, MovieRepository movies, HallRepository halls) {
        super(dataSource);
        this.movies = movies;
        this.halls = halls;
    }

    @Override
    public void save(Screening screening) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SAVE)) {
            statement.setObject(1, screening.getId());
            statement.setObject(2, screening.getMovie().getId());
            statement.setObject(3, screening.getHall().getId());
            statement.setObject(4, screening.getStartTime());
            statement.setBigDecimal(5, screening.getPrice());
            statement.setObject(6, screening.getCreatedAt());
            statement.setObject(7, screening.getUpdatedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось сохранить сеанс", e);
        }
    }

    @Override
    public void deleteById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось удалить сеанс", e);
        }
    }

    @Override
    public Optional<Screening> findById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapScreening(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти сеанс", e);
        }
    }

    @Override
    public List<Screening> findAll() {
        final List<Screening> screenings = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                screenings.add(mapScreening(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось получить список сеансов", e);
        }
        return screenings;
    }

    @Override
    public List<Screening> findByMovieId(UUID movieId) {
        return findAllBy(SQL_FIND_BY_MOVIE, movieId);
    }

    @Override
    public List<Screening> findByHallId(UUID hallId) {
        return findAllBy(SQL_FIND_BY_HALL, hallId);
    }

    private List<Screening> findAllBy(String sql, UUID id) {
        final List<Screening> screenings = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    screenings.add(mapScreening(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти сеансы", e);
        }
        return screenings;
    }

    private Screening mapScreening(ResultSet resultSet) throws SQLException {
        final UUID movieId = resultSet.getObject("movie_id", UUID.class);
        final UUID hallId = resultSet.getObject("hall_id", UUID.class);
        final Movie movie = movies.findById(movieId)
                .orElseThrow(() -> new NotFoundException("Фильм сеанса не найден"));
        final Hall hall = halls.findById(hallId)
                .orElseThrow(() -> new NotFoundException("Зал сеанса не найден"));
        return new Screening(
                resultSet.getObject("id", UUID.class),
                movie,
                hall,
                resultSet.getObject("start_time", LocalDateTime.class),
                resultSet.getBigDecimal("price"),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getObject("updated_at", LocalDateTime.class));
    }
}
