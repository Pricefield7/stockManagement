# Backend setup

## Requirements

- Java 21
- PostgreSQL
- The PostgreSQL user configured below must be allowed to create databases (`CREATEDB`).

## Local configuration

1. From this directory, copy the template:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Edit `.env` and set `DB_USERNAME` and `DB_PASSWORD` to your local PostgreSQL credentials.
3. Keep `.env` local. It is ignored by Git and must not be committed.

Spring Boot imports the optional `.env` file through `application.properties`. Environment variables supplied by the operating system can also be used.

## Run

From this directory:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

At startup, `DatabaseInitializer` connects to PostgreSQL's default `postgres` database and creates `stock_management` if it does not exist. The configured PostgreSQL user therefore needs the `CREATEDB` privilege.

Flyway manages schema migrations. Add migration scripts under:

```
src/main/resources/db/migration/
```

Hibernate is configured to validate the schema rather than create or modify tables automatically.
