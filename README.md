# Sports Club Manager

Spring Boot application for managing a sports club's players, contracts, injuries and season budgets.

## Requirements

- Java 21
- PostgreSQL
- A PostgreSQL database named `bazadate`

The application uses `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. The defaults point to `localhost:5432/bazadate`, with user `postgres` and password `postgres`. Set `DB_PASSWORD` to your local PostgreSQL password; do not commit real credentials.

## Run the application

Linux/macOS:

```bash
DB_PASSWORD=your_local_password ./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
$env:DB_PASSWORD = "your_local_password"
.`mvnw.cmd spring-boot:run
```

The application listens on port `8088` and uses the context path `/sportsclub`. Hibernate uses `ddl-auto=update` to create or update the schema.

## Run tests

```bash
./mvnw -B clean test
```

The integration and persistence tests use PostgreSQL, not H2. Configure the same `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` environment variables before running them. Test data is intentionally retained in the database; test values are generated uniquely for each run, so repeated executions do not require a cleanup step.

## REST API

Base URL: `http://localhost:8088/sportsclub`

All `/rest/**` endpoints require HTTP Basic authentication using an existing account stored in the `users` table.

Resource endpoints:

- `/rest/data/players` — player collection and CRUD operations.
- `/rest/data/budgets` — season-budget collection and CRUD operations.
- `/rest/data/users` — user collection and CRUD operations. Responses use a sanitized user view and do not expose password hashes.

Workflow endpoints:

- `/rest/appservice/players` — player registration, updates, activation/deactivation and queries.
- `/rest/appservice/budgets` — budget creation and read-only reports.
- `/rest/appservice/transactions` — income, expense, player-expense and reversal operations.

The workflow controllers resolve the acting user from the authenticated principal; the actor is not accepted from the request body.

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
