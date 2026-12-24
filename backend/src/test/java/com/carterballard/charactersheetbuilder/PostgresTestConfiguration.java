package com.carterballard.charactersheetbuilder;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Starts a throwaway PostgreSQL in Docker for the tests.
// Pattern: Spring Boot 4.2 reference, "Testcontainers", containers as Spring beans.
@TestConfiguration(proxyBeanMethods = false)
class PostgresTestConfiguration {

	// @ServiceConnection hands the container's address and login to the app,
	// in place of the spring.datasource settings.
	@Bean
	@ServiceConnection
	PostgreSQLContainer postgres() {
		// Keep in step with the image in compose.yaml.
		return new PostgreSQLContainer("postgres:18.7-trixie");
	}

}
