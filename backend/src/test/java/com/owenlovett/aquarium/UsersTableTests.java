package com.owenlovett.aquarium;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/** Checks the rules the database itself enforces. Each test is rolled back afterwards. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class UsersTableTests {

	@Autowired
	private JdbcClient jdbc;

	@Test
	void savesAUserAndFillsInIdAndCreationTime() {
		insertUser("fish@example.com");

		var row = jdbc.sql("SELECT id, created_at FROM users WHERE email = ?")
			.param("fish@example.com")
			.query()
			.singleRow();

		assertThat(row.get("id")).isNotNull();
		assertThat(row.get("created_at")).isNotNull();
	}

	@Test
	void rejectsADuplicateEmail() {
		insertUser("fish@example.com");

		assertThatThrownBy(() -> insertUser("fish@example.com"))
			.isInstanceOf(DataIntegrityViolationException.class)
			.hasMessageContaining("users_email_unique");
	}

	@Test
	void rejectsAnEmailWithUppercaseLetters() {
		assertThatThrownBy(() -> insertUser("Fish@example.com"))
			.isInstanceOf(DataIntegrityViolationException.class)
			.hasMessageContaining("users_email_lowercase");
	}

	private void insertUser(String email) {
		jdbc.sql("INSERT INTO users (email, password_hash) VALUES (?, ?)")
			.param(email)
			.param("not-a-real-hash")
			.update();
	}

}
