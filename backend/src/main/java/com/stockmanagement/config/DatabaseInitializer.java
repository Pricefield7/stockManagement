
package com.stockmanagement.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        System.out.println("DatabaseInitializer is running!");

        Environment environment = context.getEnvironment();

        String username = environment.getProperty("spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password");
        String databaseName = environment.getProperty("app.database.name");
        String host = environment.getProperty("app.database.host", "localhost");
        String port = environment.getProperty("app.database.port", "5432");

        System.out.println("Database: " + databaseName);
        System.out.println("Host: " + host);
        System.out.println("Port: " + port);
        System.out.println("Username: " + username);

        String url = "jdbc:postgresql://" + host + ":" + port + "/postgres";

        String sql = "CREATE DATABASE \"" + databaseName + "\"";

        try (Connection connection =
                     DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement()) {

            boolean exists = false;

            try (ResultSet result = connection.getMetaData().getCatalogs()) {

                while (result.next()) {
                    if (databaseName.equals(result.getString(1))) {
                        exists = true;
                        break;
                    }
                }
            }

            if (!exists) {
                statement.executeUpdate(sql);
                System.out.println("Database created: " + databaseName);
            } else {
                System.out.println("Database already exists: " + databaseName);
            }

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not initialize PostgreSQL database.", exception
            );
        }
    }
}
