package com.trustMed.claimService.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import java.sql.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.exception.ClaimDeletionConflictException;
import com.trustMed.claimService.exception.DuplicateClaimException;
import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;
import com.trustMed.claimService.repository.ClaimRepository;
import com.trustMed.claimService.repository.InsuranceRepository;
import com.trustMed.claimService.service.impl.ClaimCreationService;
import com.trustMed.claimService.service.impl.ClaimDeletionService;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxTransactionService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.trustMed.claimService.exception.NotFoundException;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:mysql://127.0.0.1:3307/trustmed_test",
		"trustmed.outbox.enabled=false"
})
@ActiveProfiles("test")
class ClaimDeletionIntegrationTest {

	@Autowired
	private ClaimCreationService claimCreationService;

	@Autowired
	private ClaimDeletionService claimDeletionService;

	@Autowired
	private ClaimRepository claimRepository;

	@Autowired
	private InsuranceRepository insuranceRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@MockBean
	private FamilyDoctorFeignClient familyDoctorFeignClient;

	@MockBean
	private TreatingDoctorFeignClient treatingDoctorFeignClient;

	@MockBean
	private InsuredQuestionnaireFeignClient insuredQuestionnaireFeignClient;

	@Autowired
	private QuestionnaireOutboxTransactionService outboxTransactionService;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@PersistenceContext
	private EntityManager entityManager;

	@BeforeEach
	void cleanDatabase() {

		assertThat(jdbcTemplate.queryForObject(
			"SELECT DATABASE()", String.class))
			.isEqualTo("trustmed_test");

		jdbcTemplate.update("DELETE FROM questionnaire_outbox");

		claimRepository.deleteAll();
		insuranceRepository.deleteAll();
	}

	// Add test methods here.
	//TC-SD-001 — Successful soft deletion
	@Test
	void shouldSoftDeleteClaimAndCancelPendingEvents() {

		// Arrange
		InsuranceClaimDTO dto = createValidDTO();

		Claim createdClaim =
				claimCreationService.createClaim(dto);

		String claimNumber = createdClaim.getClaimNumber();

		// Act
		claimDeletionService.deleteClaim(
				claimNumber, "admin-test");

		// Assert claim is retained physically
		Claim deletedClaim = claimRepository
				.findById(claimNumber)
				.orElseThrow();

		assertThat(deletedClaim.isDeleted()).isTrue();

		assertThat(deletedClaim.getDeletedAt())
			.isNotNull();

		assertThat(deletedClaim.getDeletedBy())
				.isEqualTo("admin-test");

		// Verify all pending events were cancelled
		List<String> statuses = jdbcTemplate.queryForList(
			"""
				SELECT status
				FROM questionnaire_outbox
				WHERE claim_number = ?
			""",
			String.class,
			claimNumber
		);

		assertThat(statuses).containsExactly(
			"CANCELLED",
			"CANCELLED",
			"CANCELLED"
		);

		// Verify claim is hidden from active retrieval
		assertThat(claimRepository
			.findByClaimNumberWithInsurance(claimNumber))
			.isEmpty();

		System.out.println(
			"TC-SD-001: Claim soft deleted and outbox events cancelled!"
		);
	}

	private InsuranceClaimDTO createValidDTO() {

		InsuranceClaimDTO dto = new InsuranceClaimDTO();

		dto.setPolicyNumber("PN-SD-001");
		dto.setClaimNumber("CLM-SD-001");
		dto.setInsuranceType("Health");
		dto.setInsuredName("Test Insured");
		dto.setInsuranceCompany("XYZ Insurance");
		dto.setPremiumAmount(5000.0);
		dto.setClaimAmount(50000.0);
		dto.setPolicyDate(Date.valueOf("2025-01-01"));
		dto.setClaimDate(Date.valueOf("2025-06-15"));
		dto.setAssignedTo("Test Investigator");
		return dto;
	}

	//TC-SD-002 — Reject deletion during processing
	@Test
	void shouldRejectDeletionWhenOutboxEventIsProcessing() {

		Claim claim = claimCreationService
			.createClaim(createValidDTO());

		String claimNumber = claim.getClaimNumber();

		AcquiredOutboxEvent event = outboxTransactionService
			.acquireNextEvent()
			.orElseThrow();

		assertThat(event.claimNumber()).isEqualTo(claimNumber);

		assertThatThrownBy(() ->
			claimDeletionService.deleteClaim(
				claimNumber, "admin-test"))
			.isInstanceOf(ClaimDeletionConflictException.class);

		Claim persistedClaim = claimRepository
			.findById(claimNumber)
			.orElseThrow();

		assertThat(persistedClaim.isDeleted()).isFalse();
		assertThat(persistedClaim.getDeletedAt()).isNull();
		assertThat(persistedClaim.getDeletedBy()).isNull();

		assertThat(getOutboxStatuses(claimNumber))
			.containsExactlyInAnyOrder(
				"PROCESSING", "PENDING", "PENDING");

		System.out.println("TC-SD-002: Deletion conflict verified!");
	}

	//TC-SD-003 — Idempotent deletion
	//Reason: Repeated deletion must not overwrite the original audit information.
	@Test
	void shouldPreserveAuditDetailsOnRepeatedDeletion() {

		String claimNumber = claimCreationService
			.createClaim(createValidDTO())
			.getClaimNumber();

		claimDeletionService.deleteClaim(
			claimNumber, "admin-first");

		Instant originalDeletedAt = claimRepository
			.findById(claimNumber)
			.orElseThrow()
			.getDeletedAt();

		claimDeletionService.deleteClaim(
			claimNumber, "admin-second");

		Claim persistedClaim = claimRepository
			.findById(claimNumber)
			.orElseThrow();

		assertThat(persistedClaim.isDeleted()).isTrue();

		assertThat(persistedClaim.getDeletedBy())
			.isEqualTo("admin-first");

		assertThat(persistedClaim.getDeletedAt())
			.isEqualTo(originalDeletedAt);

		assertThat(getOutboxStatuses(claimNumber))
			.containsExactly(
				"CANCELLED", "CANCELLED", "CANCELLED");

		System.out.println("TC-SD-003: Idempotent deletion verified!");
	}

	//TC-SD-004 — Nonexistent claim
	@Test
	void shouldRejectDeletionOfNonexistentClaim() {

		assertThatThrownBy(() ->
			claimDeletionService.deleteClaim(
				"CLM-NOT-FOUND", "admin-test"))
			.isInstanceOf(NotFoundException.class);

		assertThat(claimRepository.count()).isZero();

		System.out.println("TC-SD-004: Nonexistent claim rejected!");
	}

	//TC-SD-005 — Hide deleted claims
	@Test
	void shouldExcludeDeletedClaimFromActiveQueries() {

		String claimNumber = claimCreationService
			.createClaim(createValidDTO())
			.getClaimNumber();

		claimDeletionService.deleteClaim(
			claimNumber, "admin-test");

		assertThat(claimRepository.findById(claimNumber))
			.isPresent();

		assertThat(claimRepository
			.findByClaimNumberWithInsurance(claimNumber))
			.isEmpty();

		assertThat(claimRepository
			.findByClaimNumberAndDeletedFalse(claimNumber))
			.isEmpty();

		assertThat(claimRepository.findAllWithInsurance())
			.isEmpty();

		assertThat(claimRepository.findByDeletedFalse())
			.isEmpty();

		System.out.println("TC-SD-005: Deleted claim hidden from active queries!");
	}

	//TC-SD-006 — Prevent claim number reuse
	@Test
	void shouldRejectReuseOfDeletedClaimNumber() {

		String claimNumber = claimCreationService
			.createClaim(createValidDTO())
			.getClaimNumber();

		claimDeletionService.deleteClaim(
			claimNumber, "admin-test");

		assertThatThrownBy(() ->
			claimCreationService.createClaim(createValidDTO()))
			.isInstanceOf(DuplicateClaimException.class);

		assertThat(claimRepository.count()).isEqualTo(1L);

		assertThat(getOutboxStatuses(claimNumber))
			.containsExactly(
				"CANCELLED", "CANCELLED", "CANCELLED");

		System.out.println("TC-SD-006: Claim number reuse prevented!");
	}

	//TC-SD-007 — Preserve completed event history
	@Test
	void shouldPreserveCompletedEventsAndCancelRemainingEvents() {

		String claimNumber = claimCreationService
			.createClaim(createValidDTO())
			.getClaimNumber();

		AcquiredOutboxEvent firstEvent = outboxTransactionService
			.acquireNextEvent()
			.orElseThrow();

		assertThat(outboxTransactionService.markCompleted(
			firstEvent.eventId(),
			firstEvent.lockToken()))
			.isTrue();

		AcquiredOutboxEvent secondEvent = outboxTransactionService
			.acquireNextEvent()
			.orElseThrow();

		assertThat(outboxTransactionService.markFailure(
			secondEvent.eventId(),
			secondEvent.lockToken(),
			"Simulated permanent failure",
			false))
			.isTrue();

		assertThat(getOutboxStatuses(claimNumber))
			.containsExactlyInAnyOrder(
				"COMPLETED", "FAILED", "PENDING");

		claimDeletionService.deleteClaim(
			claimNumber, "admin-test");

		assertThat(getOutboxStatuses(claimNumber))
			.containsExactlyInAnyOrder(
				"COMPLETED", "CANCELLED", "CANCELLED");

		System.out.println("TC-SD-007: Completed event history preserved!");
	}

	private List<String> getOutboxStatuses(String claimNumber) {

		return jdbcTemplate.queryForList(
			"""
			SELECT status
			FROM questionnaire_outbox
			WHERE claim_number = ?
			""",
			String.class,
			claimNumber
		);
	}

	//TC-SD-008: Concurrent deletion and outbox acquisition
	//Purpose: Verify that the worker cannot acquire events locked by an ongoing deletion transaction.
	@Test
	void shouldPreventOutboxAcquisitionDuringDeletion()	throws InterruptedException {

		String claimNumber = claimCreationService
				.createClaim(createValidDTO())
				.getClaimNumber();

		TransactionTemplate transactionTemplate =
				new TransactionTemplate(transactionManager);

		ExecutorService executor =
				Executors.newSingleThreadExecutor();

		try {

			transactionTemplate.executeWithoutResult(status -> {

				// Delete within an uncommitted transaction
				claimDeletionService.deleteClaim(
						claimNumber, "admin-test");

				// Attempt acquisition from another thread
				var acquiredEvent = CompletableFuture
					.supplyAsync(
						outboxTransactionService::acquireNextEvent,
						executor)
					.orTimeout(30, TimeUnit.SECONDS)
					.join();

				// Locked events must be skipped
				assertThat(acquiredEvent).isEmpty();
			});

			// Verify committed deletion
			assertThat(claimRepository.findById(claimNumber)
				.orElseThrow()
				.isDeleted())
				.isTrue();

			assertThat(getOutboxStatuses(claimNumber))
				.containsExactly("CANCELLED", "CANCELLED", "CANCELLED");

			// Cancelled events must never be acquired
			assertThat(outboxTransactionService.acquireNextEvent())
				.isEmpty();

			System.out.println("TC-SD-008: Concurrent acquisition prevented!");

		} finally {
			executor.shutdownNow();
			assertThat(executor.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
		}
	}

	//Step 3 — TC-SD-009: Atomic rollback
	//Purpose: Verify that both claim deletion and outbox cancellation are rolled back when the enclosing database transaction fails, even after flushing changes.
	@Test
	void shouldRollbackClaimDeletionAndOutboxCancellation() {

		// Arrange
		String claimNumber = claimCreationService
			.createClaim(createValidDTO())
			.getClaimNumber();

		TransactionTemplate transactionTemplate =
			new TransactionTemplate(transactionManager);

		// Act — Simulate transaction failure
		assertThatThrownBy(() ->
			transactionTemplate.executeWithoutResult(status -> {

				claimDeletionService.deleteClaim(
						claimNumber, "admin-test");

				entityManager.flush();

				assertThat(getOutboxStatuses(claimNumber))
					.containsExactly(
						"CANCELLED",
						"CANCELLED",
						"CANCELLED");

				throw new IllegalStateException(
					"Simulated transaction failure");
			}))
		.isInstanceOf(IllegalStateException.class)
		.hasMessage("Simulated transaction failure");

		// Assert claim rollback
		Claim persistedClaim = claimRepository
			.findById(claimNumber)
			.orElseThrow();

		assertThat(persistedClaim.isDeleted()).isFalse();
		assertThat(persistedClaim.getDeletedAt()).isNull();
		assertThat(persistedClaim.getDeletedBy()).isNull();

		// Assert outbox rollback
		assertThat(getOutboxStatuses(claimNumber))
			.containsExactly(
				"PENDING", "PENDING", "PENDING");

		System.out.println("TC-SD-009: Atomic deletion rollback verified!");
	}
}