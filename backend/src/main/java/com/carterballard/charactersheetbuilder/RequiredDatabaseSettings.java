package com.carterballard.charactersheetbuilder;

import java.util.List;
import java.util.function.UnaryOperator;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.util.StringUtils;

/**
 * Stops startup when a database setting is missing or blank. An initializer runs after all
 * settings are loaded but before any bean exists, so this comes before the first connection.
 */
class RequiredDatabaseSettings implements ApplicationContextInitializer<ConfigurableApplicationContext> {

	private static final List<String> NAMES = List.of("POSTGRES_DB", "POSTGRES_USER", "POSTGRES_PASSWORD",
			"POSTGRES_PORT");

	@Override
	public void initialize(ConfigurableApplicationContext context) {
		check(context.getEnvironment()::getProperty);
	}

	// Takes "look up a setting by name" as a function, so a unit test can pass a plain Map.
	static void check(UnaryOperator<String> settings) {
		List<String> missing = NAMES.stream()
			.filter(name -> !StringUtils.hasText(settings.apply(name)))
			.toList();
		if (!missing.isEmpty()) {
			// Names only: a value in a log could leak the password.
			throw new IllegalStateException("Missing or blank database settings: " + String.join(", ", missing)
					+ ". Set them in .env (see .env.example) or as environment variables.");
		}
	}

}
