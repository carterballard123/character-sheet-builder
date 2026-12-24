package com.carterballard.charactersheetbuilder;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@IntegrationTest
class DatabaseConnectionTests {

	// The app's own client, on the app's own connection pool.
	@Autowired
	private JdbcClient jdbcClient;

	// SHOW server_version is PostgreSQL syntax and the server itself answers it.
	@Test
	void appIsConnectedToPostgres18() {
		String version = jdbcClient.sql("SHOW server_version").query(String.class).single();
		assertThat(version).startsWith("18.");
	}

}
