# Release checklist — 2.0.0

- [ ] Build RC locally with `mvn clean install` on Java 17 and 21.
- [ ] Run `mvn dependency:tree` and review resolved dependencies and known vulnerabilities.
- [ ] Verify CI on both JDKs and review JaCoCo and Surefire reports.
- [ ] Test consumer startup with and without optional Spring Data, spring-tx and springdoc dependencies.
- [ ] Verify Swagger UI and `/v3/api-docs` with springdoc 3.3.0.
- [ ] Update auth starter to consume 2.0.0-RC1 and test login, refresh, logout and password reset.
- [ ] Verify 401/403, CORS, rate limiting and migration from old tokens.
- [ ] Configure master branch protection: require PR and both CI matrix checks; block force pushes and deletion.
- [ ] After all checks pass, change project version to 2.0.0, update README and changelog, rerun CI and merge PR.
- [ ] Deploy once using `mvn clean deploy` with GitHub Packages credentials in Maven settings (server id github).
- [ ] Tag the exact published commit `v2.0.0` and create GitHub release notes.
- [ ] Publish compatible auth starter after API package is available.

Do not deploy the RC or overwrite previously published 1.0.1. No credentials belong in the repository. If publication fails, check package availability before retrying. Branch protection availability depends on repository settings and plan.
