# API Starter architecture

Single Maven JAR, automatically activated in servlet applications via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.

| Package | Responsibility |
| --- | --- |
| autoconfigure | Configuration properties and conditional beans |
| config | Security, CORS, optional OpenAPI |
| security | JWT generation/validation, filter, 401/403 handlers, security utilities |
| exception | Fallback controller advice and optional database advice |
| response / request | BaseResponse, PageResponse, request and pagination DTOs |
| validation / util | Common validation and utilities |
| email | SMTP and disabled-delivery implementations |
| logging / ratelimit | Correlation IDs and bounded local rate limiting |

## Consumer responsibilities

Provide users, login/refresh/logout workflows, persistence and permissions. Use `@PreAuthorize` for method-level checks. Custom security chains must register the JWT filter themselves. JWT authorities are snapshots; access tokens remain valid until expiry unless the consumer implements revocation.

## Configuration

Use the [sample YAML](../src/main/resources/application-sample.yml) as the property reference. `gurpreet.starter.exception.enabled=false` disables fallback exception advice. Logging and rate limiting can be disabled with their respective `enabled` properties. Email defaults to disabled. Enable SMTP only with working mail configuration. OpenAPI requires compatible springdoc dependencies; springdoc 3.3.0 is built for Boot 4.2, but consumer runtime compatibility still needs testing. `PageResponse` requires Spring Data Commons in consumers using it.

Rate limits are local to one instance, not distributed. Configure trusted proxy address resolution at the infrastructure/container level; do not trust arbitrary forwarded headers. Restrict Swagger and health endpoints as appropriate. Do not expose secrets or request bodies in logs.

## Release checks

Run `mvn clean verify` on Java 17 and 21, review coverage and dependency compatibility, and verify an actual consuming application with and without optional dependencies. Test login, refresh, logout, password reset, CORS, 401/403 and rate limiting before publishing.
