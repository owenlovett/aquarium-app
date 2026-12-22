# Aquarium Care App

A mobile app for home aquarium keepers. It will guide a new tank through the nitrogen cycle, track maintenance, help troubleshoot problems, and check livestock compatibility.

**Status:** early development. The backend starts, connects to PostgreSQL and creates its first table. There are no features yet. The full plan is in [AGENTS.md](AGENTS.md).

## Built with
- **Backend:** Java 25, Spring Boot 4, Spring Data JPA, Flyway
- **Database:** PostgreSQL 18 in Docker
- **Tests:** JUnit and Testcontainers
- **Mobile (planned):** React Native, Expo, TypeScript

## Run it locally
You need Java 25 and Docker Desktop (running). Maven isn't needed, because the project includes the Maven Wrapper. Commands are for PowerShell.

1. Create your settings file, then change the password in `.env`:
   ```powershell
   Copy-Item .env.example .env
   ```
2. Start the database:
   ```powershell
   docker compose up -d --wait
   ```
3. Start the backend:
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

The backend runs at http://localhost:8080. Every address returns 404 for now, because there are no endpoints yet. Press Ctrl+C to stop it, and run `docker compose down` to stop the database. Your data is kept.

PostgreSQL only uses the password in `.env` the first time it creates the database. To change it later, either change it inside PostgreSQL too, or run `docker compose down -v`, which **deletes all local data**.

## Run the tests
```powershell
cd backend
.\mvnw.cmd test
```

Docker must be running. The tests start their own temporary PostgreSQL, so they don't need `.env` and never touch your local data.

## Design decisions
- **Flyway owns the schema.** Each database change is a numbered SQL file in `backend/src/main/resources/db/migration`. Hibernate only checks that the Java classes match.
- **Tests use real PostgreSQL,** not an in-memory substitute, so they catch problems specific to PostgreSQL.
- **The local database listens on port 5433** and only accepts connections from the same computer.
