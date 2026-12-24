package com.carterballard.charactersheetbuilder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

// Starts the whole app on a real server, so these tests also fail if the app cannot start.
// RANDOM_PORT avoids a clash with a dev server already running on 8080.
// Pattern: Spring Boot 4.2 reference, "Testing With a Running Server".
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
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
