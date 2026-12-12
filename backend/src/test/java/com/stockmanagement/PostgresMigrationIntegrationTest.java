package com.stockmanagement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@EnabledIfSystemProperty(named = "postgres.integration", matches = "true")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5432/stock_management_ci",
        "spring.datasource.username=postgres",
        "spring.datasource.password=postgres",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate",
        "app.database.initialize=false",
        "app.jwt.secret=this-is-a-private-test-secret-with-32-characters"
})
class PostgresMigrationIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void allVersionedMigrationsAreAppliedToPostgres() {
        Integer currentVersion = jdbcTemplate.queryForObject(
                "SELECT MAX(version::integer) FROM flyway_schema_history WHERE success = TRUE",
                Integer.class);
        assertEquals(4, currentVersion);
    }

    @Test
    void databaseRejectsInvalidItemCodesAndNegativeMinimumStock() {
        jdbcTemplate.update("INSERT INTO inventory (item_code, name) VALUES (?, ?)", "PD001", "Valid item");

        assertThrows(DataAccessException.class,
                () -> jdbcTemplate.update("INSERT INTO inventory (item_code, name) VALUES (?, ?)", "pd002", "Lowercase item"));

        assertThrows(DataAccessException.class,
                () -> jdbcTemplate.update("INSERT INTO inventory (item_code, name, minimum_stock) VALUES (?, ?, ?)",
                        "PD003", "Negative minimum", -1));
    }

    @Test
    void clerkUsernameUniquenessIsCaseInsensitive() {
        jdbcTemplate.update("INSERT INTO clerks (name, username, password_hash) VALUES (?, ?, ?)",
                "Clerk One", "clerkone", "test-hash");

        assertThrows(DataAccessException.class,
                () -> jdbcTemplate.update("INSERT INTO clerks (name, username, password_hash) VALUES (?, ?, ?)",
                        "Clerk Two", "CLERKONE", "test-hash"));
    }
}
