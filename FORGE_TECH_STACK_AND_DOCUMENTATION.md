# Forge PC Builder

## Complete Technical Stack and Implementation Document

**Document version:** 1.1  
**Prepared:** 15 December 2026

## Project Summary

Forge PC Builder is a full-stack PC configuration application for authenticated users. It provides:

- PC component selection across CPU, motherboard, RAM, GPU, storage, cooler, PSU, and case categories.
- Component pricing and estimated build totals.
- Basic compatibility, power, and PSU checks.
- Estimated benchmark scores and FPS.
- Upgrade recommendations.
- Prebuilt PC templates.
- Personal saved-build storage.
- Saved-build search, loading, renaming, comparison, and deletion.
- Registration, login, JWT sessions, logout, and protected API access.

Email verification and password-reset features have been intentionally removed. The application now provides only the core account registration and sign-in flows.

## Architecture

```text
React + TypeScript browser application
                 |
                 | REST/JSON and Bearer JWT
                 v
Spring Boot REST API
                 |
                 | JPA/Hibernate
                 v
PostgreSQL or H2
```

Docker Compose packages PostgreSQL, the Spring Boot API, and an Nginx-hosted React build.

## Frontend Stack

| Technology | Version | Purpose |
|---|---:|---|
| React | 18.3.1 | Component-based interface |
| React DOM | 18.3.1 | Browser rendering |
| TypeScript | 5.7.2 | Static application typing |
| Vite | 6.0.1 | Development server and bundler |
| Tailwind CSS | 3.4.17 | CSS framework configuration |
| PostCSS | 8.4.49 | CSS transformation |
| Autoprefixer | 10.4.20 | Browser compatibility prefixes |
| Lucide React | 0.468.0 | Interface icons |
| Vitest | 3.2.4 | Frontend unit tests |

The frontend uses React hooks rather than Redux:

- `useState` stores local UI and application state.
- `useEffect` loads catalog data, validates sessions, and loads saved builds.
- `useMemo` derives component IDs and total prices.

## Frontend Structure

- `src/main.tsx`: React entry point.
- `src/App.tsx`: Application routing state, authentication state, and saved-build state.
- `src/components/AuthPage.tsx`: Login and registration interface.
- `src/components/Configurator.tsx`: Eight-category PC configuration flow.
- `src/components/BuildVisualizer.tsx`: Visual PC representation.
- `src/components/BenchmarkDashboard.tsx`: Performance, PSU, and upgrade dashboard.
- `src/components/PrebuiltGallery.tsx`: Prebuilt configuration gallery.
- `src/components/SavedBuildsVault.tsx`: Saved-build management and comparison.
- `src/services/api.ts`: REST client and JWT/localStorage integration.
- `src/types/pc.ts`: Domain type definitions.
- `src/data/catalog.ts`: Catalog and build construction utilities.
- `src/utils/compatibility.ts`: Frontend compatibility utility.
- `src/utils/format.ts`: INR formatting.
- `src/styles.css`: Responsive application design system.

## Frontend API Communication

`src/services/api.ts` performs all REST communication:

1. Uses `VITE_API_BASE_URL`, defaulting to `/api`.
2. Reads the JWT from `localStorage`.
3. Adds `Authorization: Bearer <token>` to authenticated requests.
4. Sends JSON request bodies.
5. Converts network and HTTP failures into `ApiError`.
6. Clears credentials and emits `forge:unauthorized` on HTTP 401.

Browser storage:

- `forge-jwt`: JWT bearer token.
- `forge-email`: Account email.
- `forge-name`: Account display name.

## Backend Stack

| Technology | Version | Purpose |
|---|---:|---|
| Java | 25 | Backend runtime |
| Spring Boot | 3.5.16 | REST API framework |
| Maven | 3.9 | Build and dependency management |
| Spring Web | Spring-managed | REST controllers |
| Spring Data JPA | Spring-managed | Repository interfaces |
| Hibernate | Spring-managed | JPA implementation |
| Spring Security | Spring-managed | Endpoint protection |
| BCrypt | Spring-managed | Password hashing |
| JJWT | 0.12.6 | JWT generation and validation |
| Jakarta Validation | Spring-managed | Request validation |
| PostgreSQL | 17 Alpine | Production database |
| H2 | Runtime dependency | Local in-memory database |

## Backend Structure

- `domain`: JPA entities.
- `repository`: Spring Data repositories.
- `service`: Authentication, catalog, evaluation, and saved-build logic.
- `security`: JWT filter, JWT service, and Spring Security configuration.
- `web`: REST controllers and exception handling.
- `web/dto`: Validated request and response records.

Main entities:

- `User`
- `ComponentPart`
- `PrebuiltTemplate`
- `SavedBuild`

## Authentication

### Registration

`POST /api/auth/register`:

1. Trims and lowercases the email.
2. Rejects duplicate accounts.
3. Trims the display name.
4. Hashes the password with BCrypt.
5. Saves the user.
6. Issues a JWT.

### Login

`POST /api/auth/login`:

1. Normalizes the email.
2. Finds the account case-insensitively.
3. Uses BCrypt to compare the password.
4. Returns the same HTTP 401 response for unknown email and wrong password.
5. Issues a JWT on success.

### JWTs

JWTs contain:

- Email subject.
- Issued-at time.
- Expiration time.
- HMAC signature.

The default lifetime is 12 hours. `JWT_SECRET` must contain at least 32 bytes.

The JWT filter verifies:

- Signature.
- Expiration.
- Account existence.

After validation, Spring Security receives `ROLE_USER` and a `ForgeUserPrincipal` containing the user ID and email.

### Session Startup

When React finds a stored JWT, it calls `/api/auth/me`. This replaces browser-cached identity values with server-verified account details.

### Protected Resources

Spring Security permits only `/api/auth/**` and H2 console routes without authentication. Other `/api/**` routes require a valid JWT.

Saved-build operations are owner-scoped:

- Listing uses the authenticated user ID.
- Rename and delete require both build ID and owner ID.
- Component IDs are checked for duplicates and category uniqueness.

## API Endpoints

| Method | Endpoint | Authentication | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register account |
| POST | `/api/auth/login` | Public | Login |
| GET | `/api/auth/me` | Required | Account profile |
| GET | `/api/parts` | Required | Component catalog |
| GET | `/api/prebuilds` | Required | Prebuilt catalog |
| POST | `/api/builds/evaluate` | Required | Evaluate components |
| GET | `/api/builds` | Required | List saved builds |
| POST | `/api/builds` | Required | Save a build |
| PATCH | `/api/builds/{id}` | Required | Rename a build |
| DELETE | `/api/builds/{id}` | Required | Delete a build |

## Database

### PostgreSQL

Docker Compose runs PostgreSQL 17 Alpine with a named volume:

```text
forge-postgres-data
```

Hibernate uses `ddl-auto=update` for the PostgreSQL profile.

### H2

Local standalone development uses an in-memory H2 database with PostgreSQL compatibility mode.

The H2 schema is recreated on startup.

## Docker Deployment

Docker Compose defines:

- `db`: PostgreSQL 17 database.
- `api`: Java 25 Spring Boot API.
- `web`: React build served by Nginx.

The web container exposes port `8081`. Nginx proxies `/api/` to the API container on port `8080`.

The API and database containers use automatic restart policies.

Nginx adds:

- `X-Content-Type-Options`
- `X-Frame-Options`
- Referrer policy
- Permissions policy
- Gzip compression

## Environment Configuration

```dotenv
POSTGRES_DB=forge
POSTGRES_USER=forge
DATABASE_PASSWORD=<strong database password>
JWT_SECRET=<random secret of at least 32 bytes>
CORS_ALLOWED_ORIGINS=http://localhost:8081,http://127.0.0.1:8081,http://localhost:5173,http://127.0.0.1:5173
```

## Testing

Frontend:

```powershell
npm test
```

Production frontend build:

```powershell
npm run build
```

Backend:

```powershell
cd backend
mvn test
```

## Running Locally

```powershell
docker compose up --build -d
```

- Web application: `http://localhost:8081`
- API: `http://localhost:8080`

Stop containers:

```powershell
docker compose down
```

Delete database data:

```powershell
docker compose down -v
```

## Verified Core Behavior

- Registration succeeds.
- Login succeeds.
- Stored JWT identity is server-validated.
- Protected catalog and build endpoints require authentication.
- Catalog loads 160 components.
- Saved builds can be created.
- Saved builds remain owner-scoped.
- The Docker stack starts with healthy PostgreSQL.

## Remaining Production Work

- Secure HTTP-only cookie sessions or refresh-token support.
- Login throttling and account lockout.
- Database migrations through Flyway or Liquibase.
- HTTPS and public-domain configuration.
- CI/CD pipeline.
- Monitoring, backups, and production secrets.
- Real hardware catalog, pricing, and benchmark sources.
- Controller and PostgreSQL integration tests.

The current component prices and benchmark values are estimates rather than live retailer or independently verified data.
