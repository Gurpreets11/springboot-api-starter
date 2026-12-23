# Changelog

All notable changes to this project are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/).

## [2.0.0-RC1] - Release candidate
### Added
- Typed JWT validation, JSON 403 handler and method security.
- Unit and auto-configuration context tests, Java 17/21 CI and JaCoCo reporting.
- Migration guide and security reporting policy.

### Changed
- External JWT secret required; legacy untyped tokens rejected.
- Explicit public endpoints, single CORS source and conditional servlet auto-configuration.
- Improved exception mapping, bounded rate limiting, safe email and request logging.
- Pagination capped at 100; improved validation and masking.

### Release notes
- Upgrade optional springdoc to 3.3.0 for Spring Boot 4.2.
- Release candidate is for local integration only.
- Auth starter refresh integration must be migrated before publishing.
- Dependency compatibility and full consumer integration remain release gates.

## [1.0.0] - 2026-09-02
### Added
- `JwtTokenProvider`, `JwtAuthenticationFilter` and `JwtAuthenticationEntryPoint` for stateless JWT authentication
- `SecurityConfig` with configurable public endpoints and pluggable `UserDetailsService`
- `CorsConfig` with externalized allowed origins/methods/headers via application properties
- `GlobalExceptionHandler` with unified `BaseResponse` error format for validation, security and generic exceptions
- `CustomException` hierarchy: `ResourceNotFoundException`, `BadRequestException`, `UnauthorizedException`, `ForbiddenException`, `DuplicateResourceException`
- `BaseResponse` and `PageResponse` as standard API response envelopes
- `BaseRequest` and `PageableRequest` as standard request DTO base classes
- `@ValidEnum` and `@NotBlankIfPresent` custom validation annotations
- `DateUtils`, `StringUtils` and `AppConstants` common utilities
- `StarterAutoConfiguration` with Spring Boot auto-configuration registration for zero-config consumption
- `README.md` with setup, configuration and usage instructions