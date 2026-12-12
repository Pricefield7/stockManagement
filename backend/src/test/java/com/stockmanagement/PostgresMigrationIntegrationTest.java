package com.stockmanagement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
