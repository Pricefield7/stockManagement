package com.stockmanagement.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger LOGGER =
            Logger.getLogger(DatabaseInitializer.class.getName());

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment environment = context.getEnvironment();

        if (!environment.getProperty(
                "app.database.initialize", Boolean.class, true)) {
            LOGGER.info("Automatic database initialization is disabled.");
            return;
        }

        String username = environment.getRequiredProperty("spring.datasource.username");
        String password = environment.getRequiredProperty("spring.datasource.password");
        String databaseName = environment.getRequiredProperty("app.database.name");
        String host = environment.getProperty("app.database.host", "localhost");
        String port = environment.getProperty("app.database.port", "5432");

        validateDatabaseName(databaseName);

        String postgresUrl = "jdbc:postgresql://" + host + ":" + port + "/postgres";

        try (Connection connection =
                     DriverManager.getConnection(postgresUrl, username, password)) {

            if (databaseExists(connection, databaseName)) {
                LOGGER.info(() -> "Database already exists: " + databaseName);
                return;
            }

            String sql = "CREATE DATABASE \"" + databaseName + "\"";

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(sql);
                LOGGER.info(() -> "Created database: " + databaseName);
            } catch (SQLException exception) {
                // Another application instance may have created it after our check.
                if ("42P04".equals(exception.getSQLState())) {
                    LOGGER.info(() -> "Database was created by another instance: "
                            + databaseName);
                    return;
                }
                throw exception;
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE,
                    "Could not initialize PostgreSQL database '" + databaseName + "'. "
                            + "Check the PostgreSQL service, credentials, and CREATEDB permission.",
                    exception);
            throw new IllegalStateException(
                    "Could not initialize PostgreSQL database.", exception);
        }
    }

    private boolean databaseExists(Connection connection, String databaseName)
            throws SQLException {
        try (ResultSet catalogs = connection.getMetaData().getCatalogs()) {
            while (catalogs.next()) {
                if (databaseName.equals(catalogs.getString(1))) {
                    return true;
                }
            }
        }
        return false;
    }

    private void validateDatabaseName(String databaseName) {
        if (!databaseName.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException(
                    "Database name must contain only letters, numbers, and underscores, "
                            + "and must not start with a number.");
        }
    }
}
