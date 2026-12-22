package com.trustMed.claimService.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseConnectionTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void shouldConnectToMySQLDatabase() {

		Integer result = jdbcTemplate.queryForObject(
				"SELECT 1",
				Integer.class
		);

		assertThat(result).isEqualTo(1);

		System.out.println(
				"TrustMed MySQL connection successful!"
		);
	}

	@Test
	void shouldConnectToCorrectTestDatabase() {

		String databaseName = jdbcTemplate.queryForObject(
				"SELECT DATABASE()",
				String.class
		);

		assertThat(databaseName)
				.isEqualTo("trustmed_test");

		System.out.println(
				"Connected database: " + databaseName
		);
	}

	@Test
	void shouldConnectWithCorrectDatabaseUser() {

		String databaseUser = jdbcTemplate.queryForObject(
				"SELECT CURRENT_USER()",
				String.class
		);

		assertThat(databaseUser)
				.isEqualTo("trustmed_tester@%");

		System.out.println(
				"Connected user: " + databaseUser
		);
	}
}