package com.carterballard.charactersheetbuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Plain unit test: no Spring context and no database, so it runs in milliseconds.
class RequiredDatabaseSettingsTests {

	private static final Map<String, String> ALL_SET = Map.of(
			"POSTGRES_DB", "db-value",
			"POSTGRES_USER", "user-value",
			"POSTGRES_PASSWORD", "password-value",
			"POSTGRES_PORT", "port-value");

	private Map<String, String> settings;

	// A fresh, changeable copy for each test.
	@BeforeEach
	void startWithAllSet() {
		settings = new HashMap<>(ALL_SET);
	}

	@Test
	void passesWhenAllArePresent() {
		assertThatCode(() -> RequiredDatabaseSettings.check(settings::get)).doesNotThrowAnyException();
	}

	@Test
	void namesTheMissingSetting() {
		settings.remove("POSTGRES_PORT");
		assertFailureNamesExactly("POSTGRES_PORT");
	}

	@Test
	void namesTheBlankSetting() {
		settings.put("POSTGRES_PASSWORD", "");
		assertFailureNamesExactly("POSTGRES_PASSWORD");
	}

	@Test
	void namesEveryBlankSetting() {
		settings.put("POSTGRES_DB", "");
		settings.put("POSTGRES_USER", "   ");
		settings.put("POSTGRES_PASSWORD", "\t");
		assertFailureNamesExactly("POSTGRES_DB", "POSTGRES_USER", "POSTGRES_PASSWORD");
	}

	private void assertFailureNamesExactly(String... expected) {
		Throwable failure = catchThrowable(() -> RequiredDatabaseSettings.check(settings::get));
		assertThat(failure).isInstanceOf(IllegalStateException.class);

		List<String> named = ALL_SET.keySet().stream().filter(failure.getMessage()::contains).toList();
		assertThat(named).containsExactlyInAnyOrder(expected);
		// Only the made-up values above can appear here, so this fails safely.
		assertThat(failure.getMessage()).doesNotContain(ALL_SET.values());
	}

}
