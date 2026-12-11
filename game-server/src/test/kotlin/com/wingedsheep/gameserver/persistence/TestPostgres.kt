package com.wingedsheep.gameserver.persistence

import org.testcontainers.utility.DockerImageName

/**
 * The PostgreSQL image the Testcontainers-backed persistence tests run against. Keep it on the same
 * major version as the `postgres` service in `docker-compose.yml`, and keep the CI pre-pull in
 * `.github/workflows/ci.yml` in step.
 */
val POSTGRES_TEST_IMAGE: DockerImageName = DockerImageName.parse("postgres:19-alpine")
