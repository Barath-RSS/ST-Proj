# Forge PC Builder

# Complete Technical Stack, Architecture, and Implementation Guide

**Document version:** 2.0
**Last updated:** 15 December 2026
**Repository:** https://github.com/Barath-RSS/ST-Proj
**Local web:** http://localhost:8081
**Local API:** http://localhost:8080

---

# 1. Project Summary

Forge PC Builder is a full-stack PC configuration application. It allows an authenticated user to:

- Select CPU, motherboard, RAM, GPU, storage, cooler, PSU, and case.
- Check basic socket, RAM, form-factor, GPU-length, and PSU compatibility.
- Calculate an estimated build total.
- Estimate TDP, PSU headroom, build score, FPS, bottlenecks, and expansion slots.
- View compatibility issues and smart upgrade recommendations.
- Browse prebuilt PC templates.
- Save, load, rename, compare, search, and delete personal builds.
- Register and sign in through a JWT-based API.

The application is designed with three runtime layers:

```text
React/TypeScript browser application
              |
              | HTTP/JSON + Bearer JWT
              v
Spring Boot REST API
              |
              | JPA/Hibernate
              v
PostgreSQL database
```

Docker Compose runs PostgreSQL, Spring Boot, and Nginx in containers.

Email verification and password reset are intentionally not implemented. The application supports only registration, login, and logout/session handling.

---

# 2. Complete Technology Stack

## 2.1 Frontend

| Technology | Version | Purpose |
|---|---:|---|
| React | 18.3.1 | Component-based UI and state |
| React DOM | 18.3.1 | Mounting React in the browser |
| TypeScript | 5.7.2 | Static typing |
| Vite | 6.0.1 | Development server and production bundler |
| Tailwind CSS | 3.4.17 | CSS utility setup |
| PostCSS | 8.4.49 | CSS processing |
| Autoprefixer | 10.4.20 | Browser-compatible CSS prefixes |
| Lucide React | 0.468.0 | Icons |
| Vitest | 3.2.4 | Frontend unit testing |
| Native Fetch API | Browser API | REST HTTP calls |
| localStorage | Browser API | JWT, email, and name storage |

The frontend does not use Redux or React Router. Application navigation is state-based, and application data is stored in React hooks.

## 2.2 Backend

| Technology | Version | Purpose |
|---|---:|---|
| Java | 25 | Backend language and runtime |
| Spring Boot | 3.5.16 | REST API application framework |
| Maven | 3.9 | Build and dependency management |
| Spring Web/MVC | Spring-managed | REST and JSON handling |
| Spring Data JPA | Spring-managed | Repository/database abstraction |
| Hibernate | Spring-managed | JPA implementation |
| Spring Security | Spring-managed | Endpoint protection |
| BCrypt | Spring Security | Password hashing |
| JJWT | 0.12.6 | JWT signing and parsing |
| Jakarta Validation | Spring-managed | Request validation |
| JUnit 5 | Spring-managed | Backend tests |
| Mockito | Spring-managed | Mocked unit tests |

## 2.3 Database

| Database | Runtime | Purpose |
|---|---|---|
| PostgreSQL 17 Alpine | Docker Compose | Persistent production-style database |
| H2 | Local standalone backend | In-memory development and testing |
| Hibernate/JPA | Spring application | Java entity persistence |

## 2.4 Deployment

| Technology | Purpose |
|---|---|
| Docker Desktop | Windows container runtime |
| Docker Compose | Multi-service orchestration |
| Maven build stage | Compiles the Spring Boot JAR |
| Eclipse Temurin 25 JRE | Runs the API JAR |
| Node 22 Alpine | Builds the React bundle |
| Nginx Alpine | Serves static frontend and proxies `/api` |

---

# 3. Application Architecture

```text
src/main.tsx
    |
    v
src/App.tsx
    |
    +--> AuthPage
    +--> Configurator
    +--> BuildVisualizer
    +--> BenchmarkDashboard
    +--> PrebuiltGallery
    +--> SavedBuildsVault
    |
    v
src/services/api.ts
    |
    v
Nginx /api proxy
    |
    v
Spring Controllers
    |
    v
JWT Filter + Spring Security
    |
    v
Spring Services
    |
    v
Spring Data Repositories
    |
    v
PostgreSQL
```

The browser never connects directly to a PostgreSQL socket. React communicates only with the REST API.

---

# 4. Frontend Detail

## 4.1 Entry Point

`src/main.tsx` reads `#root` from `index.html`, creates a React root, renders `App`, and enables React StrictMode.

## 4.2 Main State

`src/App.tsx` owns:

- Current page.
- Catalog.
- Prebuilt templates.
- Current component selection.
- Build name.
- Saved builds.
- User identity.
- Loading and evaluating flags.
- Server evaluation report.
- API errors.
- Success notifications.

React state is shared to child components through props and callbacks.

## 4.3 Authentication Screen

`src/components/AuthPage.tsx` has sign-in and registration modes.

Registration collects name, email, and password.

The frontend enforces:

- Required fields.
- Valid email format.
- Name maximum 100 characters.
- Email maximum 254 characters.
- Password length of 8–72 characters.

The backend repeats validation independently.

## 4.4 Component Selection

`src/components/Configurator.tsx` defines eight categories:

1. CPU
2. Motherboard
3. RAM
4. GPU
5. Storage
6. Cooler
7. PSU
8. Case

Each component row shows name, details, benchmark estimate, price, and compatibility status.

Selecting a component:

1. Updates `PCBuild` in `App.tsx`.
2. Recalculates the frontend total.
3. Clears the previous server report.
4. Replaces the previous benchmark values in the UI.

## 4.5 Estimate Build Workflow

Evaluation is staged instead of automatic.

After all eight components are selected:

1. The configurator replaces Next-category navigation with **Estimate build**.
2. The button becomes disabled and changes to **Estimating…** while waiting.
3. React sends all component IDs to `/api/builds/evaluate`.
4. The backend validates IDs and calculates the report.
5. React stores the report.
6. The dashboard renders only server-calculated metrics.

Changing any component clears `report`. Old score, FPS, PSU, build type, and expansion information cannot remain displayed as current.

The **Re-estimate build** button calls the same API path for the newly selected components.

## 4.6 Dashboard

`src/components/BenchmarkDashboard.tsx` displays:

- Overall score.
- CPU/GPU bottleneck gap.
- Estimated build type.
- TDP and recommended PSU.
- PSU headroom percentage.
- RAM slots remaining.
- M.2 and SATA slots remaining.
- SSD/HDD bays remaining.
- I/O ports.
- Estimated FPS for Counter-Strike 2, Cyberpunk 2077, Apex Legends, and Baldur's Gate 3.
- Three compatible upgrade suggestions.

Before estimation, FPS and metric values are not fabricated in the frontend.

## 4.7 Benchmark Disclaimer

The UI states that scores and FPS are curated indicative estimates. They are not:

- Live benchmark measurements.
- Live retail prices.
- Guarantees of actual game FPS.
- Independently verified benchmark results.

Public reference links include UserBenchmark PC Builder and Fusion Gaming Configurator.

## 4.8 Saved Builds

`src/components/SavedBuildsVault.tsx` supports:

- Search.
- Save.
- Load.
- Rename.
- Delete confirmation.
- Two-build comparison.
- Total-price and component summaries.

Saved-build operations call the authenticated REST API.

## 4.9 API Client

`src/services/api.ts` centralizes all network access.

The default API base is:

```text
VITE_API_BASE_URL ?? /api
```

The wrapper:

1. Creates browser `Headers`.
2. Reads `forge-jwt`.
3. Adds bearer authorization.
4. Sends JSON.
5. Detects network failures.
6. Parses API error messages.
7. Removes credentials on HTTP 401.
8. Dispatches `forge:unauthorized`.

---

# 5. Backend in Detail

## 5.1 Application Entry

`ForgeBuilderApplication.java` uses `@SpringBootApplication`.

Spring automatically:

- Scans components.
- Creates controllers and services.
- Creates JPA repositories.
- Configures security.
- Starts Tomcat.
- Runs catalog seed logic.

## 5.2 Package Structure

```text
domain
  JPA entities

repository
  Database repository interfaces

service
  Business logic

security
  JWT and Spring Security

web
  REST controllers and exceptions

web/dto
  Request and response contracts
```

## 5.3 Controllers

Main controllers:

- `AuthController`
- `PartsController`
- `PrebuiltController`
- `BuildEvaluationController`
- `SavedBuildController`

Controllers translate HTTP into service calls. Business algorithms stay in services.

`ApiExceptionHandler` converts validation and status exceptions into JSON.

## 5.4 Services

Main services:

- `AuthService`
- `BuildCompatibilityService`
- `BuildEvaluationService`
- `SavedBuildService`
- `CatalogSeeder`
- `JwtService`

## 5.5 Repositories

Important repositories:

- `UserRepository`
- `ComponentPartRepository`
- `PrebuiltTemplateRepository`
- `SavedBuildRepository`

Examples:

```text
findByEmailIgnoreCase
existsByEmailIgnoreCase
findAllByCategoryOrderByBenchmarkScoreDesc
findAllByUserIdOrderByUpdatedAtDesc
findByIdAndUserId
```

## 5.6 DTO and Validation

DTO records declare HTTP contracts.

Validated fields include:

- Email format.
- String length.
- Password minimum and maximum length.
- Required names.
- Required build names.
- Required component IDs.

Validation happens before services execute.

---

# 6. Authentication in Detail

## 6.1 Registration

`POST /api/auth/register`:

1. Trims and lowercases email.
2. Rejects duplicate emails.
3. Trims display name.
4. Hashes password with BCrypt.
5. Saves the user.
6. Issues JWT.
7. Returns email, name, and token.

The password hash is persisted. The plaintext password is not.

## 6.2 Login

`POST /api/auth/login`:

1. Normalizes email.
2. Loads user.
3. Compares BCrypt hash.
4. Returns generic HTTP 401 for unknown email or wrong password.
5. Issues a fresh JWT on success.

## 6.3 JWT Structure

Each JWT contains:

- Email subject.
- Issued-at time.
- Expiration time.
- HMAC signature.

It does not contain the password or password hash.

Default lifetime:

```text
12 hours
```

## 6.4 JWT Filter

`JwtAuthenticationFilter` runs once for every request:

1. Reads `Authorization`.
2. Requires `Bearer `.
3. Parses and verifies token.
4. Reads email subject.
5. Loads account from database.
6. Creates `ForgeUserPrincipal`.
7. Creates `ROLE_USER`.
8. Adds authentication to `SecurityContextHolder`.

Malformed or expired JWTs clear authentication.

## 6.5 Spring Security Rules

Public:

```text
/api/auth/**
/h2-console/**
```

Protected:

```text
/api/**
```

All application endpoints require authentication except public auth endpoints.

Sessions are stateless.

CSRF is disabled because bearer JWTs are used rather than cookies.

## 6.6 Browser Session

On successful login or registration:

1. Save token and identity in localStorage.
2. Load saved builds.
3. Render authenticated UI.

On reload:

1. Read token.
2. Call `/api/auth/me`.
3. Validate account against the server.
4. Restore identity.

On 401:

1. Remove browser credentials.
2. Dispatch unauthorized event.
3. Reset React identity state.
4. Return to login.

## 6.7 Security Limitations

The app does not currently implement:

- Refresh tokens.
- JWT revocation.
- Secure HTTP-only cookies.
- Password reset.
- Email verification.
- Account settings.
- Login throttling.
- Account lockout.
- Admin roles.

LocalStorage JWT storage is simpler but less secure for public deployment than secure cookies.

---

# 7. PostgreSQL Database

## 7.1 Docker Database

Docker Compose runs:

```text
postgres:17-alpine
```

The database name is `forge`, and the host exposes port `5432`.

Inside the API container, PostgreSQL uses:

```text
jdbc:postgresql://db:5432/forge
```

`db` is Compose network DNS, not a path on the Windows host.

## 7.2 Named Volume

Docker volume:

```text
forge-postgres-data
```

It persists:

- Accounts.
- Password hashes.
- Components.
- Prebuilt templates.
- Saved builds.
- Component relationships.

Container restart does not destroy data.

`docker compose down -v` does destroy the volume and database records.

## 7.3 Tables

JPA entities create structures similar to:

- `app_user`
- `component_part`
- `prebuilt_template`
- `saved_build`
- `saved_build_components`
- Additional join/collection tables

## 7.4 H2 Profile

H2 is used by standalone backend development:

```text
jdbc:h2:mem:forge
```

It is in-memory and recreated by `create-drop`.

## 7.5 Hibernate

PostgreSQL profile uses:

```properties
spring.jpa.hibernate.ddl-auto=update
```

This updates schema automatically.

Public production deployments should use Flyway or Liquibase migrations instead.

## 7.6 Database Access

Terminal:

```powershell
docker compose exec db psql -U forge -d forge
```

VS Code:

```text
Host: 127.0.0.1
Port: 5432
Database: forge
Username: forge
Password: DATABASE_PASSWORD from .env
SSL: disabled
```

---

# 8. Build Evaluation

## 8.1 Catalog Seeding

`CatalogSeeder` runs after Spring startup.

For each seed component:

1. Search category and name.
2. Update an existing seed if present.
3. Insert the component if missing.
4. Seed prebuilt templates after components exist.

The catalog currently contains approximately 160 components.

## 8.2 Component Data

`ComponentPart` stores:

- Category.
- Name.
- Details.
- INR price.
- Benchmark score.
- TDP.
- Socket.
- RAM type.
- Form factor.
- GPU length.
- PSU capacity.
- Storage interface.
- Memory capacity and module count.
- Expansion slots.
- I/O ports.

## 8.3 Compatibility

`BuildCompatibilityService` checks:

- CPU socket versus motherboard socket.
- RAM DDR type versus motherboard.
- Motherboard form factor versus case.
- GPU length versus case maximum.
- PSU capacity versus recommended wattage.
- Duplicate component categories.

TDP:

```text
sum of selected component TDP
```

Recommended PSU:

```text
ceil(TDP × 1.25 / 50) × 50
```

## 8.4 Overall Score

CPU contributes 42 percent and GPU 58 percent to the core pair.

The core pair contributes 82 percent to the final score.

Secondary parts contribute 18 percent through their average benchmark score.

The result is bounded from 0 to 100.

## 8.5 Bottleneck

The service compares CPU and GPU benchmark scores:

```text
gap = abs(CPU - GPU) / max(CPU, GPU) × 100
```

The lower core component receives the bottleneck label.

## 8.6 FPS

The backend estimates FPS using:

- CPU benchmark score.
- GPU benchmark score.
- Game-specific multipliers.
- Resolution scale.

Resolution factors:

- 1080p: 1.00
- 1440p: 0.72
- 4K: 0.44

The values are curated estimates, not live benchmark measurements.

## 8.7 Build Type

- 88+: Enthusiast 4K gaming and creator.
- 75–87: High-refresh 1440p.
- 60–74: 1440p gaming/general purpose.
- Below 60: 1080p/everyday.

## 8.8 Expansion

The report calculates:

- RAM slots remaining.
- M.2 slots remaining.
- SATA ports remaining.
- HDD bays remaining.
- SSD bays remaining.

## 8.9 Upgrade Recommendations

For each selected component:

1. Get alternatives in the same category.
2. Skip current and lower-score options.
3. Replace the category in a copy of the build.
4. Run compatibility validation.
5. Reject replacements with more compatibility issues.
6. Recalculate score.
7. Keep only positive gains.
8. Sort and return the top three.

The reason is generated from the current and replacement component names.

---

# 9. Saved Builds

## 9.1 SavedBuild Entity

Each saved build contains:

- ID.
- Owner user.
- Name.
- Created and updated timestamps.
- Total price.
- Overall score.
- Component many-to-many relationship.
- Optimistic version.

## 9.2 Saving

`POST /api/builds`:

1. Receive component IDs.
2. Reject duplicates.
3. Verify that every ID exists.
4. Reject multiple parts from one category.
5. Verify the user exists.
6. Evaluate the build.
7. Save the build and relationships.

## 9.3 Ownership

List operations filter by user ID.

Rename and delete use:

```text
findByIdAndUserId(buildId, userId)
```

Users cannot rename or delete builds owned by another account.

---

# 10. Docker Detail

## 10.1 Compose Services

`compose.yaml` defines:

```text
db
api
web
```

and a volume:

```text
forge-postgres-data
```

## 10.2 Database Container

The database service:

- Uses PostgreSQL Alpine.
- Publishes port `5432`.
- Mounts persistent data.
- Runs health checks with `pg_isready`.
- Restarts unless stopped.

## 10.3 API Container

The backend Dockerfile:

1. Uses Maven plus Temurin 25 to build.
2. Copies source and `pom.xml`.
3. Runs Maven package.
4. Copies the JAR to an Eclipse Temurin 25 JRE image.
5. Runs the JAR on port `8080`.
6. Uses a non-root runtime user.

## 10.4 Web Container

The frontend Dockerfile:

1. Uses Node 22.
2. Runs `npm ci`.
3. Runs `npm run build`.
4. Copies `dist` to Nginx.
5. Exposes port `80` internally.
6. Maps host port `8081`.

## 10.5 Nginx

Nginx:

- Serves static React files.
- Uses `try_files` for SPA fallback.
- Proxies `/api/` to `http://api:8080`.
- Adds gzip.
- Adds security headers.
- Binds to port `80`.

## 10.6 Docker URLs

Host access:

```text
Web: http://localhost:8081
API: http://localhost:8080
Database: localhost:5432
```

Container networking:

```text
api -> db:5432
web -> api:8080
```

---

# 11. Security

## 11.1 Password Hashing

BCrypt is used for passwords.

Plaintext passwords are not written to the database.

## 11.2 JWT Storage

JWT and identity values are stored in localStorage.

Potential risk:

- JavaScript access.
- XSS exposure.

Production would benefit from secure HTTP-only cookies or short-lived JWT plus refresh tokens.

## 11.3 CORS

Allowed origins are set through `CORS_ALLOWED_ORIGINS`.

Allow credentials is false because bearer auth is used.

## 11.4 Secrets

Do not commit:

- `.env`
- Database password.
- JWT secret.
- API credentials.

Only `.env.example` should contain placeholders.

## 11.5 Public Deployment

Before public deployment:

- Enable HTTPS.
- Add HSTS.
- Add database migrations.
- Add refresh/revoke support.
- Add rate limiting.
- Add monitoring and backups.
- Add login throttling.
- Use a secret manager.

---

# 12. API Reference

| Method | Endpoint | Authentication | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Create account |
| POST | `/api/auth/login` | Public | Sign in |
| GET | `/api/auth/me` | Required | Return account profile |
| GET | `/api/parts` | Required | Component catalog |
| GET | `/api/prebuilds` | Required | Prebuilt catalog |
| POST | `/api/builds/evaluate` | Required | Evaluate a build |
| GET | `/api/builds` | Required | List saved builds |
| POST | `/api/builds` | Required | Save a build |
| PATCH | `/api/builds/{id}` | Required | Rename a build |
| DELETE | `/api/builds/{id}` | Required | Delete a build |

---

# 13. Run Commands

## Start Complete App

```powershell
cd "C:\Users\LAPTOP\OneDrive\Desktop\Proj -"
docker compose up --build -d
```

Open `http://localhost:8081`.

## Stop

```powershell
docker compose down
```

Delete database:

```powershell
docker compose down -v
```

## Frontend Development

```powershell
docker compose up --build -d db api
npm ci
npm run dev
```

Open `http://localhost:5173`.

## Frontend Checks

```powershell
npm test
npm run build
npm run preview
```

## Backend Tests

```powershell
docker run --rm -v "${PWD}\backend:/workspace" -w /workspace maven:3.9-eclipse-temurin-25 mvn test
```

## Container Logs

```powershell
docker compose ps
docker compose logs -f
docker compose logs -f api
docker compose logs -f db
docker compose logs -f web
```

---

# 14. Testing and Verification

Frontend tests cover:

- Catalog requests.
- Bearer headers.
- Registration payload.
- Saved-build payload.
- 401 credential clearing.
- API unavailable errors.
- Account profile retrieval.

Backend tests cover:

- Authentication.
- Build evaluation.
- Catalog seeding.
- Low versus high component scores.
- Low versus high FPS.
- Expansion slots.
- Upgrade recommendations.

Live verification has confirmed:

- PostgreSQL healthy.
- Web HTTP 200.
- Protected API endpoints return 401 without JWT.
- Registration and login succeed.
- Catalog loads 160 components.
- Low/high build reports differ.
- Saved builds can be created.
- Estimate report clears after component changes.
- Estimate build button has a visible label.

---

# 15. Remaining Production Work

- HTTPS and domain setup.
- Secure session architecture.
- Refresh tokens or server-side session tokens.
- Password reset and email verification.
- Email service provider.
- Login throttling.
- Rate limiting.
- Database migrations.
- CI/CD.
- Backups.
- Monitoring.
- Real component price data.
- Real benchmark datasets.
- Controller and PostgreSQL integration tests.

Component prices and benchmark values are current curated estimates, not live or independently verified data.

---

# 16. Important Files

| File | Responsibility |
|---|---|
| `src/App.tsx` | Main React state and estimate flow |
| `src/services/api.ts` | REST and JWT client |
| `src/components/AuthPage.tsx` | Sign-in and registration |
| `src/components/Configurator.tsx` | Eight-step component selection |
| `src/components/BenchmarkDashboard.tsx` | Score, FPS, expansion, and upgrades |
| `src/components/SavedBuildsVault.tsx` | Saved-build management |
| `src/styles.css` | Complete application styling |
| `backend/pom.xml` | Java dependencies |
| `AuthController.java` | Authentication endpoints |
| `JwtService.java` | JWT creation and parsing |
| `JwtAuthenticationFilter.java` | JWT request validation |
| `SecurityConfiguration.java` | Security and CORS |
| `BuildEvaluationService.java` | Build metrics and recommendations |
| `CatalogSeeder.java` | Hardware catalog seed |
| `compose.yaml` | Docker services |
| `Dockerfile` | Frontend container |
| `backend/Dockerfile` | API container |
| `deploy/nginx.conf` | Nginx proxy and SPA routing |
