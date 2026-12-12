# Stock Management Backend

## Requirements

- Java 21
- PostgreSQL
- A PostgreSQL user with `CREATEDB` permission when automatic database initialization is enabled.

## Local configuration

Copy the template and edit it:

```powershell
Copy-Item .env.example .env
```

Set the PostgreSQL username/password and replace `JWT_SECRET` with a private random value of at least 32 characters. Keep `.env` local; it is ignored by Git and must never be committed.

Optional first-clerk bootstrap variables:

- `CLERK_INITIAL_NAME`
- `CLERK_INITIAL_USERNAME`
- `CLERK_INITIAL_PASSWORD` (at least 12 characters)

When all three are set and that username does not already exist, the application creates the first active clerk with a BCrypt password hash. The bootstrap does not overwrite existing clerk accounts. To provision another clerk without an admin panel, set a new username/name/password in the local environment and restart once; the runner creates that account only if the username is new. To disable or re-enable an account, update its `active` column through an authorized PostgreSQL session. For example: `UPDATE clerks SET active = FALSE WHERE username = 'clerk1';`. Do not use the example values as real credentials.

`DB_INITIALIZE=true` creates the database automatically. The configured PostgreSQL user must be able to connect to the `postgres` maintenance database and have `CREATEDB`; set it to `false` if the database is provisioned separately.

## Run and verify

From this directory:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

Flyway owns database schema changes. Migrations are under `src/main/resources/db/migration/`. Never edit an already-applied migration; add the next version instead. Hibernate validates the schema and does not create or alter tables.

Migration history:

- V1: initial clerks, vendors, inventory, inventory batches, vendor items and invoices tables.
- V2: case-insensitive unique vendor GST number.
- V3: item code must be two uppercase letters followed by three digits (for example `PD001`).
- V4: normalized unique clerk usernames and nonblank inventory/clerk names.

Before applying V3 to a populated database, existing item codes must already match the required uppercase two-letter/three-digit format. Before applying V4, resolve blank clerk names/usernames and any usernames that become duplicates after trimming and lowercasing. Flyway will stop on invalid existing data rather than silently deleting records.

## Authentication

All API endpoints except `POST /api/auth/login` require a bearer token:

```
Authorization: Bearer <accessToken>
```

Login returns a JWT valid for eight hours. Passwords are stored using BCrypt. Disabled clerks cannot log in, and their existing token is rejected on the next authenticated request because the active flag is checked on each request.

## API endpoints

### Authentication

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/login` | Clerk login |
| GET | `/api/auth/me` | Current clerk profile |

### Vendors

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/vendors` | Create vendor |
| GET | `/api/vendors` | List vendors |
| GET | `/api/vendors/{id}` | Get vendor |
| PUT | `/api/vendors/{id}` | Update vendor |
| DELETE | `/api/vendors/{id}` | Delete vendor |

Vendor account numbers are masked in API responses. Vendor names are not unique under the current business rules.

### Inventory and batches

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/inventory` | Create item |
| GET | `/api/inventory` | List items with aggregate stock |
| GET | `/api/inventory/low-stock` | Items whose total stock is below minimum |
| GET | `/api/inventory/{id}` | Get item |
| PUT | `/api/inventory/{id}` | Update item |
| DELETE | `/api/inventory/{id}` | Delete item if no related records prevent it |
| GET | `/api/inventory/{inventoryId}/batches` | List price-based stock batches |

Item codes are trimmed and normalized to uppercase in the service. The accepted format is exactly two letters followed by three digits, such as `PD001`. Duplicate codes are rejected. Stock shown for an item is the sum of its batches.

### Vendor-item associations

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/vendor-items` | Associate vendor and item with a price |
| GET | `/api/vendor-items/vendor/{vendorId}` | List items supplied by a vendor |
| GET | `/api/vendor-items/inventory/{inventoryId}` | List vendors for an item |
| PUT | `/api/vendor-items/{id}` | Update association and latest price |
| DELETE | `/api/vendor-items/{id}` | Remove association |

### Invoices

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/invoices` | Record purchase invoice and update stock |
| GET | `/api/invoices` | List invoice headers |
| GET | `/api/invoices/{id}` | Get invoice header |
| POST | `/api/invoices/{id}/payments` | Record an additional payment |

Invoice totals are calculated by the backend from the submitted item quantities and unit prices, then discount, freight and GST are applied. Payment status is derived from the amount paid: `CREDIT` (nothing paid), `PARTIAL` (part paid), or `CASH` (fully paid). A recorded purchase adds quantities to the matching item/price batch and updates that vendor's latest item price.

**Important schema decision:** This project currently has no `invoice_items` table by design. Item lines are accepted during invoice creation to calculate totals and update stock, but are not retained as invoice-wise history. Invoice read endpoints therefore return invoice headers only.

## Architecture and error handling

Business rules belong in services; controllers handle HTTP; repositories handle persistence. Request/response DTOs keep JPA entities out of the API. Validation failures return 400, missing resources 404, duplicate/foreign-key conflicts 409, and invalid login 401.

Unit tests cover vendor behavior, item-code normalization, invoice totals/stock updates and clerk login. The full Maven verification and PostgreSQL integration checks must pass before this branch is considered ready to merge.
