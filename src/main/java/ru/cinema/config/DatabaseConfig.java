package ru.cinema.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public final class DatabaseConfig {

    private static final String DEFAULT_URL = "jdbc:postgresql://127.0.0.1:5434/cinema";
    private static final String DEFAULT_USERNAME = "cinema";
    private static final String DEFAULT_PASSWORD = "cinema";

    private DatabaseConfig() {
    }

    public static DataSource createDataSource() {
        final HikariConfig config = new HikariConfig();
        config.setJdbcUrl(readSetting("DB_URL", DEFAULT_URL));
        config.setUsername(readSetting("DB_USERNAME", DEFAULT_USERNAME));
        config.setPassword(readSetting("DB_PASSWORD", DEFAULT_PASSWORD));
        config.setMaximumPoolSize(10);
        return new HikariDataSource(config);
    }

    private static String readSetting(String name, String defaultValue) {
        final String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
