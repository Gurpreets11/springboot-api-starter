# Spring Boot API Starter

Reusable Maven library for servlet-based Spring Boot REST APIs. Provides JWT access-token authentication, Spring Security, CORS, response envelopes, exception handling, validation, request logging, local rate limiting and optional SMTP delivery. User persistence and authentication workflows belong to the consuming application or springboot-auth-starter.

## Build locally

Java 17 or 21 and Maven are required. The POM currently declares Spring Boot 4.2.0 and library version 2.0.0-RC1; dependency compatibility must be verified before release.

```sh
mvn clean verify
mvn install
```

Use the local build for development only; do not deploy the refactored code under an already published version.

## Consume the library (local release candidate)

```xml
<dependency>
    <groupId>com.gurpreet.starter</groupId>
    <artifactId>springboot-api-starter</artifactId>
    <version>2.0.0-RC1</version>
</dependency>
```

For GitHub Packages configure the `github` Maven server credentials outside source control and use `https://maven.pkg.github.com/Gurpreets11/springboot-api-starter` as repository URL. Use the actual published version after release.

Copy relevant settings from [application-sample.yml](src/main/resources/application-sample.yml). Set `JWT_SECRET` to a securely generated random secret of at least 32 UTF-8 bytes. Provide a `UserDetailsService` for username/password authentication. Supply application-specific controllers and persistence. No starter component scan is required.

## Configuration and migration

See [project documentation](docs/PROJECT_DOCUMENTATION.md) and [migration guide](docs/MIGRATION.md). Review public endpoints, CORS origins, trusted proxy configuration and email delivery before production use.

## Tests and CI

Run `mvn clean verify`. Surefire reports are in `target/surefire-reports`; JaCoCo HTML report is in `target/site/jacoco/index.html`. GitHub Actions verifies Java 17 and 21 and uploads reports. Coverage is reported, not enforced yet. CI does not publish packages.

## Security

See [SECURITY.md](SECURITY.md). Do not publish until the auth starter migration and consumer integration checks pass.

MIT license.
