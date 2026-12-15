# Forge PC Builder

Forge is a React/Vite PC configurator backed by a Spring Boot API and PostgreSQL. Users must sign in or register before the catalog and builder are available. Registration collects a name, email, and password; passwords are stored as BCrypt hashes.

## Run the complete app with Docker

1. Install Docker Desktop with Compose.
2. Copy `.env.example` to `.env`. Set a unique database password and replace `JWT_SECRET` with a randomly generated secret of at least 32 characters. Keep `.env` private and use separate strong values for every deployed environment.
3. Build and start PostgreSQL, the API, and the production web server:

   ```powershell
   docker compose up --build -d
   ```

4. Open <http://localhost:8081>. The web server forwards `/api` requests to the Java API. The API is also available directly at <http://localhost:8080/api>.

The database uses a named Docker volume, so accounts and saved builds survive container restarts. Stop services with `docker compose down`; use `docker compose down -v` only when you intend to delete all database data.

For deployment, configure `DATABASE_PASSWORD`, `JWT_SECRET`, and `POSTGRES_*` variables in the hosting platform's secret manager instead of committing `.env`. Put the web service behind HTTPS and configure the public port with `WEB_PORT` if needed. If you host the API on a separate origin, set `CORS_ALLOWED_ORIGINS` to the exact frontend origin and build the frontend with `VITE_API_BASE_URL` set to that API's `/api` URL. The API uses the PostgreSQL profile in Compose; for local standalone development it defaults to H2. All application data endpoints require a valid account token.

## Local frontend development

Start PostgreSQL and the API with `docker compose up --build -d db api`, then run:

```powershell
npm ci
npm run dev
```

Open <http://localhost:5173>. Vite proxies `/api` to the local API at port 8080.

## Checks

```powershell
npm test
npm run build
```

With Java 25 and Maven installed, run `mvn clean test` from `backend`.

Component prices and benchmark indices are seeded estimates for comparison, not live retailer prices or independently verified benchmark results.
