# Spring PetClinic

A Spring Boot 4 + Thymeleaf + Spring Data JPA sample app for a veterinary
clinic: owners, pets, visits and vets, translated into several languages.
Java 17 or newer (full JDK). Build with the Maven wrapper (`./mvnw`); a Gradle
build exists too, but Maven is what CI and the factory use.

## Set up a fresh checkout

No install step and no env files: `./mvnw` downloads Maven and the dependencies
on first use. The default database is in-memory H2, loaded with sample data at
startup, so nothing else has to be running.

## Run the dev server

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=<port>
```

Then open `http://localhost:<port>/`. Omit the argument to use port 8080.
Don't sign in or submit forms against anything but this local H2 instance: the
data resets on every restart.

## Validate

```bash
factory/checks.sh
```

It runs `./mvnw -B -ntp verify`: Spring Java Format validation, nohttp
checkstyle, compile and the test suite. Don't hand-format Java to satisfy the
formatter; run `./mvnw spring-javaformat:apply` to fix formatting, then re-run
the checks. `PostgresIntegrationTests` is left out of `factory/checks.sh`
because it binds the fixed host port 5432; CI still runs it.

## Layout

- `src/main/java/org/springframework/samples/petclinic/`: `owner/` (owners,
  pets, visits), `vet/`, `system/` (config, welcome, error), `model/`.
- `src/main/resources/templates/`: Thymeleaf pages and `fragments/`.
- `src/main/resources/messages/`: i18n bundles. Every user-facing string goes
  through a message key, and `I18nPropertiesSyncTest` keeps the languages in
  step.
- `src/main/resources/db/{h2,mysql,postgres}/`: schema and sample data.
- `src/main/scss/`: styles, compiled to `static/resources/css/petclinic.css`
  only by `./mvnw package -P css`.

## Software factory

`/factory run` builds every open GitHub issue labeled `factory` through
intake → spec → build → gate → review → approve, one PR per issue. State is in
`factory/jobs/` (gitignored); `factory/bin/job` is its only writer. Checks:
`factory/checks.sh`. Dashboard: `cd factory && python3 -m http.server`, then
open http://localhost:8000/dashboard.html.

Each job works in its own git worktree, a full checkout of the repo at
`.worktrees/<job-id>` (gitignored). A tool run from the repo root that doesn't
read `.gitignore` sees those copies too; exclude `.worktrees/` in its config.
