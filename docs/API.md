# API Documentation

Base path: **`/api/v1/`**

All endpoints are JSON over HTTPS in production. Authentication is introduced in
Phase 2 and is not active yet.

## Response envelope

Successful responses use the standard envelope:

```json
{
  "success": true,
  "message": "Request completed successfully",
  "data": {}
}
```

Errors use:

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "email": "must be a well-formed email address"
  },
  "timestamp": "2026-12-03T10:15:30Z",
  "path": "/api/v1/example"
}
```

Appropriate HTTP status codes are used (`200`, `201`, `204`, `400`, `401`, `403`,
`404`, `409`, `500`).

## Pagination

List endpoints follow these defaults:

| Parameter | Default | Rules |
|---|---|---|
| `page` | `0` | Zero-based |
| `size` | `20` | Maximum `100` |
| `sort` | endpoint-specific | Must be allowlisted |

List responses place paging metadata in `data`:

```json
{
  "success": true,
  "message": "Request completed successfully",
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
}
```

## Implemented endpoints (Phase 0)

### `GET /api/v1/health`

Application-level health check used by the frontend foundation shell.

**Response `200 OK`**

```json
{
  "success": true,
  "message": "DayFlow API is running",
  "data": {
    "status": "UP",
    "service": "dayflow-backend",
    "timestamp": "2026-12-03T10:15:30Z"
  }
}
```

### `GET /actuator/health`

Spring Boot Actuator operational health endpoint. Database details are shown
only when the `dev` profile is active.

## Planned endpoints (not implemented)

The following are documented for planning only. They must not be implemented
before their phase is approved. Phase 1 adds a schema and persistence layer, so
it adds no endpoints.

| Phase | Area | Example endpoints |
|---|---|---|
| 2 | Authentication | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout`, `GET/PUT /api/v1/users/me` |
| 3 | Workspaces | `GET/POST /api/v1/workspaces`, `GET/PATCH/DELETE /api/v1/workspaces/{id}`, `GET/POST /api/v1/workspaces/{id}/members`, `PATCH/DELETE /api/v1/workspaces/{id}/members/{userId}` |
| 4 | Projects | `GET/POST /api/v1/workspaces/{id}/projects`, `GET/PATCH/DELETE /api/v1/projects/{id}` |
| 5 | Tasks | `GET/POST /api/v1/projects/{id}/tasks`, `GET/PUT/PATCH/DELETE /api/v1/tasks/{id}`, `PATCH /api/v1/tasks/{id}/status`, `PATCH /api/v1/tasks/{id}/position` |
| Deferred | Categories | `GET/POST /api/v1/categories`, `PUT/DELETE /api/v1/categories/{id}` |
| Deferred | Scheduler | `GET/POST /api/v1/schedules`, `PUT/DELETE /api/v1/schedules/{id}` |
| Deferred | Academics | `GET/POST /api/v1/subjects`, `PUT/DELETE /api/v1/subjects/{id}` |
| Deferred | Reminders | `GET/POST /api/v1/reminders`, `DELETE /api/v1/reminders/{id}` |
| Deferred | Notifications | `GET /api/v1/notifications`, `PATCH /api/v1/notifications/{id}/read`, `PATCH /api/v1/notifications/read-all` |
| Deferred | Progress | `GET /api/v1/progress/summary`, `GET /api/v1/progress/trends` |

## Authentication contract (Phase 2)

- Access token: short-lived JWT held **in memory only**.
- Refresh token: opaque value delivered in a `Secure`, `HttpOnly`,
  `SameSite` cookie; only its hash is stored in MySQL.
- Refresh tokens are rotated on use and revoked on logout.
- Cookie-authenticated operations are CSRF-protected.
- The authenticated user ID comes from the Spring Security context, never from
  the request body or query string.
