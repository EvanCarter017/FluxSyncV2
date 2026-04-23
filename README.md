# FluxSync V1 Full-Stack Deliverable

This version completes all layers from the architecture with executable artifacts.

## Implemented layers

1. Presentation layer
   - `frontend/` Vue + TypeScript + Axios + Yjs project skeleton.
   - Gateway static index page for quick health verification.

2. Access layer
   - OpenResty + Lua implements JWT login/refresh/logout/auth validation.
   - Internal auth delegation to backend login API.
   - WebSocket and REST traffic protected by JWT checks.

3. Application layer
   - Spring Boot business APIs:
     - `/api/auth/login`
     - `/api/mfa/totp/*`
     - `/api/files/*`
   - TOTP optional enable (default off).
   - JDBC-backed file metadata persistence.
   - WebSocket collaboration endpoint: `/ws/collab`.

4. Data layer
   - MySQL in compose for relational data.
   - Redis for JWT blacklist revocation.
   - MinIO as object storage target URL.

5. Resource layer
   - Docker Compose orchestrates: openresty/app/nginx/mysql/redis/minio.

## Security constraints

- Refresh token TTL default: `604800` (7 days).
- TOTP default off; user can opt-in through TOTP APIs.

## Quick verify

- Unit tests: `cd backend && mvn test`
- Run stack: `cd infra && docker compose up`
