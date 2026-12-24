package com.carterballard.charactersheetbuilder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;

@IntegrationTest
class HealthEndpointTests {

	@Autowired
	private RestTestClient client;

	@Test
	void healthIsUp() {
		client.get().uri("/actuator/health")
			.exchange()
			.expectStatus().isOk()
			.expectBody().jsonPath("$.status").isEqualTo("UP");
	}

	// Guards the allow-list in application.properties: env would expose configuration.
	@Test
	void envIsNotExposed() {
		client.get().uri("/actuator/env")
			.exchange()
			.expectStatus().isNotFound();
	}

}
