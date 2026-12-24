package com.carterballard.charactersheetbuilder.error;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

// Lets a test turn health DOWN without stopping the database other tests share. Never packaged.
@Component
class SwitchableHealthIndicator implements HealthIndicator {

	// volatile: the test thread writes it, a server thread reads it.
	volatile boolean down;

	@Override
	public Health health() {
		return down ? Health.down().build() : Health.up().build();
	}

}
