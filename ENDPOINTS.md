# MK1 Backend API Endpoints

This document describes what each endpoint currently does, including:
- Golden path examples (successful/common flow)
- Edge case examples (authorization, not found, validation-like behavior)

## Base Notes

- Base URL (local): `http://localhost:8080`
- Auth model: JWT bearer token
- Public endpoints:
  - `POST /auth/login`
  - `POST /auth/register`
  - `/h2-console/**`
- All other endpoints require:

```http
Authorization: Bearer <token>
```

- Most create/update endpoints return `200 OK` (not `201 Created`).
- Many endpoints accept DTO-shaped JSON. Unknown fields are ignored by Spring/Jackson.
- Objective completion for stats is considered when `quantity >= targetValue` on the objective due day.

---

## Auth Endpoints

### `POST /auth/register`
Register a new user, assign default role, and return JWT.

Golden path:

```http
POST /auth/register
Content-Type: application/json

{
  "username": "alice",
  "password": "secret123",
  "email": "alice@example.com",
  "nombre": "Alice"
}
```

Response:

```json
{
  "token": "<jwt>"
}
```

Edge cases:
- Username already exists -> `400 Bad Request` with message `"Username already exists"`
- Missing required logical fields can still pass at controller level if DB constraints do not reject them.

### `POST /auth/login`
Authenticate username/password and return JWT.

Golden path:

```http
POST /auth/login
Content-Type: application/json

{
  "username": "alice",
  "password": "secret123"
}
```

Response:

```json
{
  "token": "<jwt>"
}
```

Edge cases:
- Wrong credentials -> `401 Unauthorized` with body `"Bad credentials"`

---

## Usuario Endpoints (`/usuarios`)

### `GET /usuarios`
Return all users as `UsuarioDto` (password not exposed).

### `GET /usuarios/{id}`
Return one user by id.

Edge case:
- Not found -> `404 Not Found`

### `POST /usuarios`
Create user from `UsuarioDto`.

Golden path:

```http
POST /usuarios
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "bob",
  "pwd": "rawpwd",
  "email": "bob@example.com",
  "nombre": "Bob"
}
```

### `PUT /usuarios/{id}`
Update existing user by id.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /usuarios/{id}`
Delete by id.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

### `GET /usuarios/me`
Get current authenticated user from security context username.

Edge cases:
- No auth context / user not resolvable -> `401 Unauthorized`

### `GET /usuarios/{id}/premios`
Get premios associated with a user.

Edge case:
- User not found -> `404 Not Found`

### `GET /usuarios/sorted-by-streak`
Return all users sorted by `racha` descending.

### `GET /usuarios/sorted-by-streak/parted?page=0&size=20`
Paged variant of sorted-by-streak.

---

## Meta Endpoints (`/metas`)

### `GET /metas`
Return all metas as `MetaDto`.

### `GET /metas/{id}`
Return one meta.

Edge case:
- Not found -> `404 Not Found`

### `POST /metas`
Create meta from `MetaDto`. Service attaches current authenticated user as owner.

Golden path:

```http
POST /metas
Authorization: Bearer <token>
Content-Type: application/json

{
  "nombre": "Cut phase",
  "currentStreak": 0
}
```

### `PUT /metas/{id}`
Update meta by id.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /metas/{id}`
Delete meta.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

### `GET /metas/light`
Return current user metas using `MetaLightDto` (`id`, `nombre`, `currentStreak`, `lastStreakDay`).

Edge cases:
- If user id cannot be resolved, result is empty list (service fallback), still `200 OK`.

---

## Objetivo Endpoints (`/objetivos`)

### `GET /objetivos`
Return all objetivos as `ObjetivoDto`.

### `GET /objetivos/{id}`
Return one objetivo.

Edge case:
- Not found -> `404 Not Found`

### `POST /objetivos`
Create objetivo from `ObjetivoDto`.

Golden path:

```http
POST /objetivos
Authorization: Bearer <token>
Content-Type: application/json

{
  "nombre": "Run 5k",
  "type": "DAILY_QUOTA",
  "unit": "km",
  "deadline": "2026-05-01 00:00:00",
  "metaId": 1
}
```

### `PUT /objetivos/{id}`
Update objetivo by id.

The same DTO is used; `unit` can be updated as a plain string.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /objetivos/{id}`
Delete objetivo.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

### `GET /objetivos/meta/{metaId}/light`
Return objetivos for a meta using `ObjetivoLightDto` (`id`, `deadline`, `dayMask`, `targetValue`, `unit`, `weekRep`, `type`).

Authorization and ownership checks:
- `401 Unauthorized` if current user id cannot be resolved
- `404 Not Found` if meta does not exist
- `403 Forbidden` if meta exists but belongs to another user

Golden path:

```http
GET /objetivos/meta/1/light
Authorization: Bearer <owner-token>
```

Response example:

```json
[
  {
    "id": 10,
    "deadline": "2026-05-01 00:00:00.0",
    "dayMask": 127,
    "targetValue": 10.0,
    "unit": "km",
    "weekRep": 1,
    "type": "DAILY_QUOTA"
  }
]
```

Edge note:
- `nombre` is not part of this light DTO.

### `GET /objetivos/dia?fecha=YYYY-MM-DD`
Return all objectives the current authenticated user must complete on a specific day, including that day register when it exists.

Authorization behavior:
- `401 Unauthorized` if current user id cannot be resolved

Golden path:

```http
GET /objetivos/dia?fecha=2026-01-15
Authorization: Bearer <token>
```

Response example:

```json
[
  {
    "objetivoId": 12,
    "nombre": "Drink water",
    "unit": "liters",
    "deadline": "2026-01-15 00:00:00.0",
    "metaId": 3,
    "registro": {
      "id": 55,
      "fechaRegistro": "2026-01-15 09:00:00.0",
      "quantity": 2.0,
      "objetivoId": 12
    }
  },
  {
    "objetivoId": 13,
    "nombre": "Study",
    "unit": "hours",
    "deadline": "2026-01-15 00:00:00.0",
    "metaId": 3,
    "registro": null
  }
]
```

---

## Registro Endpoints (`/registros`)

### `GET /registros`
Return all registros as `RegistroDto`.

### `GET /registros/{id}`
Return one registro.

Edge case:
- Not found -> `404 Not Found`

### `POST /registros`
Create registro and trigger streak processing (`StreakService.processRegistroUpdate`).

Golden path:

```http
POST /registros
Authorization: Bearer <token>
Content-Type: application/json

{
  "fechaRegistro": "2026-05-01 10:00:00",
  "quantity": 12.0,
  "objetivoId": 10
}
```

### `PUT /registros/{id}`
Update registro and trigger streak processing.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /registros/{id}`
Delete registro.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

### `GET /registros/objetivo/{objetivoId}`
Return registros for one objetivo, with ownership checks through objetivo -> meta -> usuario.

Authorization and ownership checks:
- `401 Unauthorized` if current user id is unavailable
- `404 Not Found` if objetivo/meta chain not found
- `403 Forbidden` if objetivo belongs to another user

Golden path:

```http
GET /registros/objetivo/10
Authorization: Bearer <owner-token>
```

---

## Premio Endpoints (`/premios`)

### `GET /premios`
List premios as `PremioDto`.

### `GET /premios/{id}`
Get premio by id.

Edge case:
- Not found -> `404 Not Found`

### `POST /premios`
Create premio.

### `PUT /premios/{id}`
Update premio.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /premios/{id}`
Delete premio.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

---

## Permiso Endpoints (`/permisos`)

### `GET /permisos`
List permisos as `PermisoDto`.

### `GET /permisos/{id}`
Get permiso by id.

Edge case:
- Not found -> `404 Not Found`

### `POST /permisos`
Create permiso.

### `PUT /permisos/{id}`
Update permiso.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /permisos/{id}`
Delete permiso.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

---

## Rol Endpoints (`/roles`)

### `GET /roles`
List roles as `RolDto`.

### `GET /roles/{id}`
Get role by id.

Edge case:
- Not found -> `404 Not Found`

### `POST /roles`
Create role.

### `PUT /roles/{id}`
Update role.

Edge case:
- Not found -> `404 Not Found`

### `DELETE /roles/{id}`
Delete role.

Edge cases:
- Exists -> `204 No Content`
- Not found -> `404 Not Found`

---

## Stats Endpoints (`/stats`)

All stats endpoints are JWT protected and scoped to the current user from token claims/context.

### `GET /stats/daily?fecha=YYYY-MM-DD`
Daily KPI snapshot for the authenticated user.

Response fields:
- `fecha`
- `objetivosProgramados`
- `objetivosCompletados`
- `completionRate`
- `objetivosPendientes`
- `registrosDelDia`
- `metasImpactadas`

### `GET /stats/summary?from=YYYY-MM-DD&to=YYYY-MM-DD`
Range summary.

Response fields:
- `from`, `to`, `dias`
- `objetivosProgramados`, `objetivosCompletados`, `completionRate`
- `diasConAlMenosUnObjetivoCompletado`
- `bestDayByCompletionRate` (nullable)

Validation:
- `400 Bad Request` when `from > to`

### `GET /stats/trend/completion?from=YYYY-MM-DD&to=YYYY-MM-DD&bucket=day|week`
Completion trend points grouped by day or week.

Validation:
- `400 Bad Request` when `from > to`
- `400 Bad Request` when `bucket` is not `day` or `week`

### `GET /stats/metas/performance?from=YYYY-MM-DD&to=YYYY-MM-DD&sort=completionRate|completed|scheduled`
Meta-level performance list.

Validation:
- `400 Bad Request` when `from > to`
- `400 Bad Request` when `sort` is not one of allowed values

### `GET /stats/objetivos/performance?from=YYYY-MM-DD&to=YYYY-MM-DD&sort=completionRate|completed|scheduled&limit=1..100`
Objective-level performance list.

Validation:
- `400 Bad Request` when `from > to`
- `400 Bad Request` when `sort` is invalid
- `400 Bad Request` when `limit` is outside `1..100`

### `GET /stats/streak`
Return streak snapshot:
- `currentStreak`
- `bestStreak`
- `lastStreakDay`

### `GET /stats/calendar?month=YYYY-MM`
Calendar view for one month.

Validation:
- `400 Bad Request` when `month` format is invalid

---

## End-to-End Golden Path Example (Auth -> Meta -> Objetivo -> Registro)

1. Register/login and get token
2. Create meta (`POST /metas`)
3. Create objetivo under that meta (`POST /objetivos`)
4. Create registro with `quantity >= targetValue` (`POST /registros`)
5. Streak service updates objective deadline and possibly increments `meta.currentStreak`

This is the standard path your streak tests are validating.
