package com.trustMed.claimService.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.trustMed.claimService.bean.QuestionnaireOutbox;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.repository.QuestionnaireOutboxRepository;
import com.trustMed.claimService.service.impl.ClaimCreationService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:mysql://127.0.0.1:3307/trustmed_e2e",
    "spring.datasource.username=trustmed_tester",
    "spring.datasource.password=${TRUSTMED_TEST_DB_PASSWORD}",
    "spring.jpa.hibernate.ddl-auto=validate",
    "spring.jpa.open-in-view=false",
    "spring.sql.init.mode=never",
    "spring.flyway.enabled=false",
    "spring.liquibase.enabled=false",
    "eureka.client.enabled=false",
    "spring.cloud.config.enabled=false"
})
@ActiveProfiles("e2e")
class ClaimOutboxRollbackIntegrationTest {

	private static final String CLAIM_NUMBER = "CLM98991";
	private static final String POLICY_NUMBER = "PN98991";

	private static final String ERROR_MESSAGE =
			"Simulated outbox insertion failure";

	@Autowired
	private ClaimCreationService claimCreationService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@PersistenceContext
	private EntityManager entityManager;

	@MockBean
	private QuestionnaireOutboxRepository outboxRepository;

	@Test
	void shouldRollbackClaimWhenOutboxInsertionFails() {

		// Step 1: Verify correct database.
		assertEquals(
				"trustmed_e2e",
				jdbcTemplate.queryForObject(
						"SELECT DATABASE()", String.class));

		// Step 2: Verify test records do not exist.
		assertEquals(0, countClaims());
		assertEquals(0, countOutboxEvents());

		InsuranceClaimDTO dto = createTestClaim();

		// Step 3: Simulate partial outbox insertion.
		doAnswer(invocation -> {

			assertTrue(TransactionSynchronizationManager
					.isActualTransactionActive());

			List<QuestionnaireOutbox> events =
					invocation.getArgument(0);

			assertEquals(3, events.size());

			// Verify claim was inserted in the transaction.
			assertEquals(1, countClaims());

			// Write the first outbox event to MySQL.
			entityManager.persist(events.get(0));
			entityManager.flush();

			assertEquals(1, countOutboxEvents());

			System.out.println(
					"Claim inserted successfully");

			System.out.println(
					"First outbox event inserted successfully");

			// Simulate failure after partial insertion.
			throw new DataIntegrityViolationException(
					ERROR_MESSAGE);

		}).when(outboxRepository).saveAll(any());

		// Step 4: Execute claim creation.
		DataIntegrityViolationException exception =
				assertThrows(
						DataIntegrityViolationException.class,
						() -> claimCreationService.createClaim(dto));

		assertEquals(ERROR_MESSAGE, exception.getMessage());

		// Step 5: Verify that the transaction rolled back.
		assertEquals(0, countClaims(),
				"Claim must be rolled back");

		assertEquals(0, countOutboxEvents(),
				"Outbox events must be rolled back");

		verify(outboxRepository, times(1)).saveAll(any());

		System.out.println(
				"PASS: Claim and outbox events rolled back");
	}

	private InsuranceClaimDTO createTestClaim() {

		InsuranceClaimDTO dto = new InsuranceClaimDTO();

		dto.setClaimNumber(CLAIM_NUMBER);
		dto.setPolicyNumber(POLICY_NUMBER);
		dto.setInsuranceType("Reimbursement");
		dto.setInsuredName("E2E Rollback Test");
		dto.setInsuranceCompany("E2E Test Insurance");
		dto.setPremiumAmount(5000.0);
		dto.setClaimAmount(25000.0);
		dto.setPolicyDate(Date.valueOf("2026-01-01"));
		dto.setClaimDate(Date.valueOf("2026-12-01"));
		dto.setAssignedTo("E2E Investigator");

		return dto;
	}

	private int countClaims() {

		return jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM claim "
				+ "WHERE claim_number = ?",
				Integer.class,
				CLAIM_NUMBER);
	}

	private int countOutboxEvents() {

		return jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM questionnaire_outbox "
				+ "WHERE claim_number = ?",
				Integer.class,
				CLAIM_NUMBER);
	}
}