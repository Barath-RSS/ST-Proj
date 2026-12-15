# Render Deployment Guide

## 1. Push the repository

Render can deploy directly from the GitHub repository.

Make sure these files exist:

- `render.yaml`
- `Dockerfile`
- `backend/Dockerfile`
- `backend/docker-entrypoint.sh`
- `deploy/nginx.conf`

## 2. Create the Blueprint

In the Render dashboard:

1. Select **New**.
2. Select **Blueprint**.
3. Connect the `Barath-RSS/ST-Proj` repository.
4. Render reads `render.yaml`.

The blueprint creates:

- `forge-postgres`
- `forge-api`
- `forge-web`

## 3. Configure secrets

Render generates `JWT_SECRET` when `generateValue: true` is supported by the Blueprint.

Set `CORS_ALLOWED_ORIGINS` on `forge-api`:

```text
https://forge-web.onrender.com
```

Use the exact final web URL. Include `https://`.

Set `VITE_API_BASE_URL` on `forge-web`:

```text
https://forge-api.onrender.com/api
```

Replace both hostnames with the actual Render hostnames.

## 4. Deploy order

Deploy the API before the web build is final because `VITE_API_BASE_URL` must include the API URL.

The API uses:

- `SPRING_PROFILES_ACTIVE=postgres`
- `DATABASE_URL` from Render PostgreSQL
- `JWT_SECRET`
- `CORS_ALLOWED_ORIGINS`

The API health path is:

```text
/actuator/health
```

## 5. Verify API

After the API starts:

```text
https://forge-api.onrender.com/actuator/health
```

Expected:

```json
{"status":"UP"}
```

Test authentication protection:

```text
https://forge-api.onrender.com/api/parts
```

An unauthenticated request should return HTTP 401.

## 6. Verify web

Open:

```text
https://forge-web.onrender.com
```

Register an account and verify that the browser can:

- Load the catalog.
- Select components.
- Estimate a build.
- Save a build.
- Reload and restore the JWT session.

## 7. Custom domain

After a domain is available:

1. Add the domain to `forge-web`.
2. Add the web domain to `CORS_ALLOWED_ORIGINS`.
3. Set `VITE_API_BASE_URL` to the API domain plus `/api`.
4. Redeploy the web service.

Render provides HTTPS certificates for custom domains.

## 8. Database backup

The free PostgreSQL plan is for development and may have retention or expiration limits. For production, use a paid managed PostgreSQL plan and enable backups.

Do not use `docker compose down -v` on Render; that command only affects local Docker volumes.
