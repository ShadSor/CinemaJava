package ru.cinema.repository.jdbc;

import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.entity.Ticket;
import ru.cinema.domain.exception.DatabaseException;
import ru.cinema.domain.exception.NotFoundException;
import ru.cinema.repository.ScreeningRepository;
import ru.cinema.repository.TicketRepository;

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

public class JdbcTicketRepository extends JdbcRepository<Ticket> implements TicketRepository {

    private static final String COLUMNS =
            "id, screening_id, seat_row, seat_number, customer_name, price, created_at, updated_at";

    private static final String SQL_SAVE = """
            INSERT INTO tickets (id, screening_id, seat_row, seat_number, customer_name, price,
                                 created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                screening_id = EXCLUDED.screening_id,
                seat_row = EXCLUDED.seat_row,
                seat_number = EXCLUDED.seat_number,
                customer_name = EXCLUDED.customer_name,
                price = EXCLUDED.price,
                updated_at = EXCLUDED.updated_at
            """;

    private static final String SQL_FIND_BY_ID =
            "SELECT " + COLUMNS + " FROM tickets WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT " + COLUMNS + " FROM tickets";

    private static final String SQL_FIND_BY_SCREENING =
            "SELECT " + COLUMNS + " FROM tickets WHERE screening_id = ? ORDER BY seat_row, seat_number";

    private static final String SQL_FIND_BY_CUSTOMER =
            "SELECT " + COLUMNS + " FROM tickets WHERE customer_name ILIKE ?";

    private static final String SQL_DELETE =
            "DELETE FROM tickets WHERE id = ?";

    private final ScreeningRepository screenings;

    public JdbcTicketRepository(DataSource dataSource, ScreeningRepository screenings) {
        super(dataSource);
        this.screenings = screenings;
    }

    @Override
    public void save(Ticket ticket) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SAVE)) {
            statement.setObject(1, ticket.getId());
            statement.setObject(2, ticket.getScreening().getId());
            statement.setInt(3, ticket.getRow());
            statement.setInt(4, ticket.getSeat());
            statement.setString(5, ticket.getCustomerName());
            statement.setBigDecimal(6, ticket.getPrice());
            statement.setObject(7, ticket.getCreatedAt());
            statement.setObject(8, ticket.getUpdatedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось сохранить билет", e);
        }
    }

    @Override
    public void deleteById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось удалить билет", e);
        }
    }

    @Override
    public Optional<Ticket> findById(UUID id) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapTicket(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти билет", e);
        }
    }

    @Override
    public List<Ticket> findAll() {
        final List<Ticket> tickets = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                tickets.add(mapTicket(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось получить список билетов", e);
        }
        return tickets;
    }

    @Override
    public List<Ticket> findByScreeningId(UUID screeningId) {
        final List<Ticket> tickets = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_SCREENING)) {
            statement.setObject(1, screeningId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tickets.add(mapTicket(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось получить билеты сеанса", e);
        }
        return tickets;
    }

    @Override
    public List<Ticket> findByCustomerName(String name) {
        final List<Ticket> tickets = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_CUSTOMER)) {
            statement.setString(1, "%" + name.trim() + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tickets.add(mapTicket(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось найти билеты покупателя", e);
        }
        return tickets;
    }

    private Ticket mapTicket(ResultSet resultSet) throws SQLException {
        final UUID screeningId = resultSet.getObject("screening_id", UUID.class);
        final Screening screening = screenings.findById(screeningId)
                .orElseThrow(() -> new NotFoundException("Сеанс билета не найден"));
        return new Ticket(
                resultSet.getObject("id", UUID.class),
                screening,
                resultSet.getInt("seat_row"),
                resultSet.getInt("seat_number"),
                resultSet.getString("customer_name"),
                resultSet.getBigDecimal("price"),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getObject("updated_at", LocalDateTime.class));
    }
}
