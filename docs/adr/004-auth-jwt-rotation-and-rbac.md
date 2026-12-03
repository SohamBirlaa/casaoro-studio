# ADR-004: Authentication, Refresh Token Rotation & RBAC

**Status:** Accepted  
**Date:** 2026-12-03  
**Context:** CasaOro Studio serves three roles (`customer`, `designer`, `admin`) from a single Android APK and backend API, requiring strong protection against credential stuffing, stolen refresh tokens, privilege escalation, and IDOR.

## Decision
1. **Password Hashing:** `Argon2id` (`argon2-cffi` / `pwdlib[argon2]`) with safe memory/time defaults; plaintext passwords never logged or persisted.
2. **JWT Access + Rotating Refresh Tokens:**
   - Short-lived `access_token` (`15 min`, HS256/EdDSA signed with `JWT_SECRET`, claims: `sub`, `role`, `jti`, `exp`, `iat`).
   - Long-lived `refresh_token` (`7 days`), stored server-side as a SHA-256 hash in `refresh_tokens` with `family_id` and `revoked` flag.
   - Each `/auth/refresh` call atomically revokes the presented token and issues a new token in the same `family_id`. Presenting an already-revoked token revokes the entire `family_id` (reuse detection) and forces re-login.
3. **RBAC & Object Ownership:**
   - A single reusable FastAPI dependency `require_role(*allowed_roles)` inspects the verified JWT user and returns `403 Forbidden` when insufficient.
   - Public `/auth/register` always creates `role = "customer"`; role promotion requires `admin` via `PATCH /api/v1/admin/users/{id}/role`.
   - Every user-owned resource (`designs`, `leads`, `bookings`, `chat_sessions`) enforces `resource.user_id == current_user.id` unless `current_user.role in ("admin", "designer")` where scoped (e.g., assigned designer).
4. **Android Storage & Refresh Interceptor:**
   - Tokens stored in Preferences DataStore (`1.3.0`) encrypted via Android Keystore / Tink AEAD.
   - OkHttp `Authenticator` serializes concurrent 401 refreshes with a mutex (`synchronized` / `Mutex`), retries once with the new token, and clears local session on refresh failure.

## Consequences
- **Positive:** Instant revocation on logout or token theft, zero trust in client-supplied roles or IDs, seamless UX across 15-minute access windows.
- **Negative:** Requires a DB lookup on `/auth/refresh` (acceptable since refresh happens at most every 15 minutes).
