# Migration from the original 1.0.1 implementation

Apply phases 1–5 before phase 6. The POM version remains unchanged locally pending release.

1. Configure a random JWT secret (minimum 32 UTF-8 bytes). Old tokens without `token_type` are rejected; require re-login. Use `validateRefreshToken` and `parseRefreshToken` for refresh JWTs, not legacy `validateToken` or access-token claim helpers. Reload current user authorities and account status in the auth starter.
2. Replace broad `/api/auth/**` public rules with explicit endpoints. Logout is protected by default. Explicitly allow registration if needed. Stateful security requires CSRF. Custom chains must add the JWT filter. Review CORS origins.
3. Error response fields remain unchanged; status codes and generic error messages may differ. Custom advice should take precedence. Optional database advice requires Spring transaction classes.
4. Rate limiter uses resolved remote address, bounded buckets (default 10000) and idle expiry (600 seconds). New clients may receive 429 at capacity. SMTP failures propagate; disabled email silently skips delivery. Request logging no longer records usernames or bodies. Update logback configuration if copied previously.
5. Page size is capped at 100; validate request DTOs and whitelist sort fields. Sort direction is case-insensitive ASC/DESC. Short sensitive strings are fully masked; negative masking lengths are rejected.
6. Run `mvn clean verify` and review CI reports. No coverage threshold or automated publishing is enabled yet.

Do not deploy the API starter independently of the corresponding auth starter changes. Plan a coordinated deployment and token invalidation. Existing consumer database migrations must not be rewritten.
