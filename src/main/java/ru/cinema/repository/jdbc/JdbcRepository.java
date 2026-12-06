package ru.cinema.repository.jdbc;

import ru.cinema.domain.entity.AbstractEntity;
import ru.cinema.repository.MyRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

public abstract class JdbcRepository<E extends AbstractEntity<UUID>> implements MyRepository<E, UUID> {

    protected final DataSource dataSource;

    protected JdbcRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    protected Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
