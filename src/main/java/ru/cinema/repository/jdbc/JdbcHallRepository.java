package ru.cinema.repository.jdbc;

import ru.cinema.domain.entity.Hall;
import ru.cinema.domain.exception.DatabaseException;
import ru.cinema.repository.HallRepository;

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

public class JdbcHallRepository extends JdbcRepository<Hall> implements HallRepository {

    private static final String COLUMNS =
            "id, name, row_count, seats_per_row, created_at, updated_at";

    private static final String SQL_SAVE = """
            INSERT INTO halls (id, name, row_count, seats_per_row, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                name = EXCLUDED.name,
                row_count = EXCLUDED.row_count,
                seats_per_row = EXCLUDED.seats_per_row,
                updated_at = EXCLUDED.updated_at
            """;

    private static final String SQL_FIND_BY_ID =
            "SELECT " + COLUMNS + " FROM halls WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT " + COLUMNS + " FROM halls";

    private static final String SQL_FIND_BY_NAME =
            "SELECT " + COLUMNS + " FROM halls WHERE lower(name) = lower(?)";

    private static final String SQL_DELETE =
            "DELETE FROM halls WHERE id = ?";

    public JdbcHallRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void save(Hall hall) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SAVE)) {
            statement.setObject(1, hall.getId());
            statement.setString(2, hall.getName());
            statement.setInt(3, hall.getRows());
            statement.setInt(4, hall.getSeatsPerRow());
            statement.setObject(5, hall.getCreatedAt());
            statement.setObject(6, hall.getUpdatedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось сохранить зал", e);
        }
    }

    @Override
    public void deleteById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось удалить зал", e);
        }
    }

    @Override
    public Optional<Hall> findById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapHall(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти зал", e);
        }
    }

    @Override
    public List<Hall> findAll() {
        final List<Hall> halls = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                halls.add(mapHall(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось получить список залов", e);
        }
        return halls;
    }

    @Override
    public Optional<Hall> findByName(String name) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_NAME)) {
            statement.setString(1, name.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapHall(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти зал по названию", e);
        }
    }

    private Hall mapHall(ResultSet resultSet) throws SQLException {
        return new Hall(
                resultSet.getObject("id", UUID.class),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getObject("updated_at", LocalDateTime.class),
                resultSet.getString("name"),
                resultSet.getInt("row_count"),
                resultSet.getInt("seats_per_row"));
    }
}
