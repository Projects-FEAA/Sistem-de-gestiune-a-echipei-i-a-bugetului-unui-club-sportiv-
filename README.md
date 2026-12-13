# Sports Club Manager

Spring Boot application for managing a sports club's players, contracts, injuries and season budgets.

## Requirements

- Java 21
- PostgreSQL 16 or newer
- A PostgreSQL database named `bazadate`

The application uses `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. The local default is `jdbc:postgresql://localhost:5433/bazadate`, with user `postgres` and password `postgres`. Set `DB_PASSWORD` to your local PostgreSQL password; do not commit real credentials.

## Run the application

Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/bazadate"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_local_password"
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
DB_URL=jdbc:postgresql://localhost:5433/bazadate \
DB_USERNAME=postgres DB_PASSWORD=your_local_password ./mvnw spring-boot:run
```

The application listens on port `8088` and uses the context path `/sportsclub`. Hibernate uses `ddl-auto=update` to create or update the schema.

## Run tests

Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/bazadate"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_local_password"
.\mvnw.cmd -B clean test
```

Linux/macOS:

```bash
DB_URL=jdbc:postgresql://localhost:5433/bazadate \
DB_USERNAME=postgres DB_PASSWORD=your_local_password ./mvnw -B clean test
```

The persistence and REST integration tests use PostgreSQL. Test data is intentionally retained in the database; unique usernames, jersey numbers and seasons are generated for each run, so repeated executions do not require a cleanup step. GitHub Actions starts an isolated PostgreSQL service for the same test command.

## REST API

Base URL: `http://localhost:8088/sportsclub`. All `/rest/**` endpoints require HTTP Basic authentication using an existing account stored in the `users` table.

Resource endpoints:

- `/rest/data/players` — player collection and CRUD operations. Reads are available to coach, manager, financial and doctor roles; writes are restricted to coach and manager.
- `/rest/data/budgets` — season-budget collection and CRUD operations. Reads are available to manager and financial roles; writes are restricted to financial.
- `/rest/data/users` — user collection and CRUD operations, restricted to manager. Responses use a sanitized `UserView` and do not expose password hashes.

Workflow endpoints:

- `/rest/appservice/players` — player registration, updates, activation/deactivation and queries. Writes require coach or manager.
- `/rest/appservice/budgets` — budget creation and read-only reports. Operations require financial.
- `/rest/appservice/transactions` — income, expense, player-expense and reversal operations. Operations require financial.

The workflow controllers resolve the acting user from the authenticated principal; the actor is not accepted from the request body. Contract operations require manager and injury operations require doctor at the application-service layer.

## Inspect data created by tests

Connect to the `bazadate` database and run:

```sql
SELECT * FROM players ORDER BY created_at DESC;
SELECT * FROM contracts ORDER BY created_at DESC;
SELECT * FROM season_budgets ORDER BY created_at DESC;
SELECT * FROM transactions ORDER BY created_at DESC;
SELECT * FROM audit_records ORDER BY timestamp DESC;
```

These queries intentionally show retained test records as well as application data. Do not truncate or delete rows just to rerun tests.
