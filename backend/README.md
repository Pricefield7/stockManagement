# Backend setup

## Requirements

- Java 21
- PostgreSQL
- A PostgreSQL user with permission to create databases when automatic database initialization is enabled.

## Local configuration

1. From this directory, copy the example configuration:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Edit `.env` and set `DB_USERNAME` and `DB_PASSWORD` to your local PostgreSQL credentials.
3. Keep `.env` local. It is ignored by Git and must never be committed.

Spring Boot imports the optional `.env` file through `application.properties`. Operating-system environment variables can also provide these values.

Example variables:

- `DB_HOST`: PostgreSQL host (default: `localhost`)
- `DB_PORT`: PostgreSQL port (default: `5432`)
- `DB_NAME`: application database name (default: `stock_management`)
- `DB_USERNAME`: PostgreSQL username
- `DB_PASSWORD`: PostgreSQL password
- `DB_INITIALIZE`: create the database automatically (default: `true`)

When `DB_INITIALIZE=true`, the configured PostgreSQL user must be able to connect to the `postgres` maintenance database and have the `CREATEDB` privilege. Set it to `false` if the database is provisioned separately.

## Run

From this directory:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

At startup, `DatabaseInitializer` creates the configured database if it does not exist and automatic initialization is enabled.

Flyway manages schema migrations. Add new migration scripts under:

```
src/main/resources/db/migration/
```

Do not edit a migration that has already been applied to a database. Add a new versioned migration instead.

Hibernate validates the schema rather than creating or modifying tables automatically. Before applying the vendor GST uniqueness migration to an existing populated database, resolve any non-empty GST numbers that duplicate after trimming and ignoring case. Flyway will stop the migration if such duplicates exist; it will not alter or delete vendor records.

## Vendor API

All vendor endpoints use request and response DTOs. JPA entities are not exposed directly over HTTP.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/vendors` | Create a vendor |
| GET | `/api/vendors` | List vendors |
| GET | `/api/vendors/{id}` | Get one vendor |
| PUT | `/api/vendors/{id}` | Replace vendor details |
| DELETE | `/api/vendors/{id}` | Delete a vendor |

Create/update requests require a non-empty `name`. Email and field lengths are validated. Missing vendors return HTTP 404; invalid requests return HTTP 400; duplicate GST numbers and database relationship conflicts return HTTP 409. GST numbers are normalized to uppercase and enforced as unique by a PostgreSQL migration. Vendor names are not unique because the current business rules do not define them as unique.
