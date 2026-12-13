#!/usr/bin/env bash
# The repo's checks. Exit 0 only when the branch is fit to review.
#
# The gate runs this script from the main checkout with the job's worktree as
# the working directory. Keep it fast, deterministic and non-interactive: no
# watch modes, no prompts, nothing that rewrites files.
#
# Mirrors CI (.github/workflows/maven-build.yml): `./mvnw -B verify` runs the
# Spring Java Format validation, nohttp checkstyle, compile and all tests
# (Docker-based integration tests skip themselves when Docker is unavailable).
#
# PostgresIntegrationTests is excluded: it starts Postgres through
# docker-compose.yml on the fixed host port 5432, so it fails whenever anything
# else holds that port and would collide between factory jobs that run
# concurrently. CI still runs it. MySqlIntegrationTests stays in: Testcontainers
# gives it a random port.
set -euo pipefail

./mvnw -B -ntp verify -Dtest='!PostgresIntegrationTests' -Dsurefire.failIfNoSpecifiedTests=false
