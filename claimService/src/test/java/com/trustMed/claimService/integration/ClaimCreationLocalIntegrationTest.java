package com.trustMed.claimService.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.when;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.times;

import com.trustMed.claimService.service.impl.ClaimServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.bean.Insurance;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.exception.DuplicateClaimException;
import com.trustMed.claimService.exception.InsuranceConflictException;
import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;
import com.trustMed.claimService.repository.ClaimRepository;
import com.trustMed.claimService.repository.InsuranceRepository;
import com.trustMed.claimService.service.impl.ClaimCreationService;

import jakarta.validation.ConstraintViolationException;

@SpringBootTest
@ActiveProfiles("test")
class ClaimCreationLocalIntegrationTest {

	@Autowired
	private ClaimServiceImpl claimService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
    private ClaimCreationService claimCreationService;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private InsuranceRepository insuranceRepository;

    // Prevent actual remote service calls

    @MockBean
    private FamilyDoctorFeignClient familyDoctorFeignClient;

    @MockBean
    private TreatingDoctorFeignClient treatingDoctorFeignClient;

    @MockBean
    private InsuredQuestionnaireFeignClient insuredQuestionnaireFeignClient;

    @BeforeEach
    void cleanDatabase() {

        // Delete child records before parent records
        claimRepository.deleteAll();
        insuranceRepository.deleteAll();
    }

    // TC-M3-001
    @Test
    void shouldCreateClaimWithNewInsurance() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        // Act
        Claim savedClaim =
                claimCreationService.createClaim(dto);

        // Assert claim creation
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify insurance creation
        Insurance insurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        assertThat(insurance.getInsuranceId())
                .isPositive();

        // Verify persisted claim
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        // Verify Claim and Insurance relationship
        assertThat(persistedClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(insurance.getInsuranceId());

        // Verify record counts
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        System.out.println(
                "TC-M3-001: Claim creation successful!"
        );
    }

 // TC-M3-002
    @Test
    void shouldCreateClaimWithExistingInsurance() {

        // Arrange - First claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        // Create first claim with new insurance
        Claim firstClaim =
                claimCreationService.createClaim(firstDTO);

        // Capture original insurance ID
        int existingInsuranceId =
                firstClaim.getInsurance().getInsuranceId();

        // Verify initial database state
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Arrange - Second claim with same insurance
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002");

        secondDTO.setClaimAmount(75000.0);

        secondDTO.setClaimDate(
                Date.valueOf("2026-12-20")
        );

        // Act
        Claim secondClaim =
                claimCreationService.createClaim(secondDTO);

        // Assert second claim creation
        assertThat(secondClaim).isNotNull();

        assertThat(secondClaim.getClaimNumber())
                .isEqualTo("CLM-IT-002");

        // Verify insurance reuse
        assertThat(secondClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(existingInsuranceId);

        // Retrieve both claims from database
        Claim persistedFirstClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        Claim persistedSecondClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-002")
                .orElseThrow();

        // Verify individual claim amounts
        assertThat(persistedFirstClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(persistedSecondClaim.getClaimAmount())
                .isEqualTo(75000.0);

        // Verify both claims reference the same insurance
        assertThat(persistedFirstClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(
                        persistedSecondClaim.getInsurance()
                                .getInsuranceId()
                );

        // Verify final database record counts
        assertThat(claimRepository.count())
                .isEqualTo(2L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        System.out.println(
                "TC-M3-002: Existing insurance reused successfully!"
        );
    }

 // TC-M3-003
    @Test
    void shouldRejectDuplicateClaimNumber() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Verify initial database state
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Arrange - Duplicate claim request
        InsuranceClaimDTO duplicateDTO = createValidDTO();

        duplicateDTO.setClaimNumber("CLM-IT-001");
        duplicateDTO.setPolicyNumber("PN-IT-002");
        duplicateDTO.setClaimAmount(90000.0);

        // Act and Assert - Verify exception
        assertThatThrownBy(() ->
                claimCreationService.createClaim(duplicateDTO))
                .isInstanceOf(DuplicateClaimException.class)
                .hasMessageContaining(
                        "Claim already exists with claim number: CLM-IT-001"
                );

        // Verify no duplicate claim was created
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        // Verify no unnecessary insurance was created
        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-002",
                        "XYZ Insurance"))
                .isEmpty();

        // Retrieve original claim from database
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        // Verify original claim amount remains unchanged
        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        // Verify original insurance relationship remains unchanged
        assertThat(persistedClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-003: Duplicate claim rejected successfully!"
        );
    }

 // TC-M3-004
    @Test
    void shouldCreateSeparateInsuranceForDifferentCompanies() {

        // Arrange - First claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim firstClaim =
                claimCreationService.createClaim(firstDTO);

        // Arrange - Second claim
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002");
        secondDTO.setInsuranceCompany("ABC Insurance");
        secondDTO.setClaimAmount(75000.0);

        // Act
        Claim secondClaim =
                claimCreationService.createClaim(secondDTO);

        // Verify claim creation
        assertThat(firstClaim).isNotNull();
        assertThat(secondClaim).isNotNull();

        // Retrieve first insurance
        Insurance firstInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        // Retrieve second insurance
        Insurance secondInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "ABC Insurance")
                .orElseThrow();

        // Verify different insurance IDs
        assertThat(firstInsurance.getInsuranceId())
                .isNotEqualTo(secondInsurance.getInsuranceId());

        // Verify same policy number
        assertThat(firstInsurance.getPolicyNumber())
                .isEqualTo(secondInsurance.getPolicyNumber());

        // Verify different insurance companies
        assertThat(firstInsurance.getInsuranceCompany())
                .isNotEqualTo(secondInsurance.getInsuranceCompany());

        // Retrieve persisted claims
        Claim persistedFirstClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        Claim persistedSecondClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-002")
                .orElseThrow();

        // Verify first claim relationship
        assertThat(persistedFirstClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(firstInsurance.getInsuranceId());

        // Verify second claim relationship
        assertThat(persistedSecondClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(secondInsurance.getInsuranceId());

        // Verify database record counts
        assertThat(claimRepository.count())
                .isEqualTo(2L);

        assertThat(insuranceRepository.count())
                .isEqualTo(2L);

        System.out.println(
                "TC-M3-004: Separate insurance records created successfully!"
        );
    }

 // TC-M3-005
    @Test
    void shouldRollbackInsuranceWhenClaimCreationFails() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        // Intentionally violate entity validation
        dto.setClaimDate(null);

        // Verify initial database state
        assertThat(claimRepository.count())
                .isEqualTo(0L);

        assertThat(insuranceRepository.count())
                .isEqualTo(0L);

        // Act and Assert
        assertThatThrownBy(() ->
                claimCreationService.createClaim(dto))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("Claim date is required")
                .satisfies(exception -> {

                    ConstraintViolationException violationException =
                            (ConstraintViolationException) exception;

                    assertThat(
                            violationException.getConstraintViolations())
                            .anySatisfy(violation -> {

                                assertThat(violation.getPropertyPath()
                                        .toString())
                                        .isEqualTo("claimDate");

                                assertThat(violation.getMessage())
                                        .isEqualTo("Claim date is required");
                            });
                });

        // Verify claim was not persisted
        assertThat(claimRepository.count())
                .isEqualTo(0L);

        // Verify insurance creation was rolled back
        assertThat(insuranceRepository.count())
                .isEqualTo(0L);

        // Verify specific insurance record does not exist
        assertThat(insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance"))
                .isEmpty();

        // Verify specific claim does not exist
        assertThat(claimRepository.findById("CLM-IT-001"))
                .isEmpty();

        System.out.println(
                "TC-M3-005: Transaction rollback successful!"
        );
    }

 // TC-M3-006
    @Test
    void shouldTrimClaimNumberAndPreventDuplicateClaims() {

        // Arrange - Claim number with whitespace
        InsuranceClaimDTO dto = createValidDTO();

        dto.setClaimNumber("  CLM-IT-001  ");

        // Act - Create claim
        Claim savedClaim =
                claimCreationService.createClaim(dto);

        // Verify normalized claim number
        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Retrieve persisted claim
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        // Verify normalized value in database
        assertThat(persistedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify initial record counts
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify duplicate rejection after normalization
        String[] duplicateClaimNumbers = {
                "CLM-IT-001",
                " CLM-IT-001 ",
                "CLM-IT-001  "
        };

        for (String duplicateClaimNumber : duplicateClaimNumbers) {

            InsuranceClaimDTO duplicateDTO = createValidDTO();

            duplicateDTO.setClaimNumber(duplicateClaimNumber);

            assertThatThrownBy(() ->
                    claimCreationService.createClaim(duplicateDTO))
                    .isInstanceOf(DuplicateClaimException.class)
                    .hasMessageContaining(
                            "Claim already exists with claim number: CLM-IT-001"
                    );
        }

        // Verify no duplicate records were created
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Create another claim with whitespace
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002  ");

        Claim secondClaim =
                claimCreationService.createClaim(secondDTO);

        assertThat(secondClaim.getClaimNumber())
                .isEqualTo("CLM-IT-002");

        assertThat(claimRepository.findById("CLM-IT-002"))
                .isPresent();

        // Verify final database state
        assertThat(claimRepository.count())
                .isEqualTo(2L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        System.out.println(
                "TC-M3-006: Claim number normalization successful!"
        );
    }

 // TC-M3-007
    @Test
    void shouldPreventConcurrentDuplicateClaimCreation()
            throws Exception {

        // Arrange - Create existing insurance with a setup claim
        claimCreationService.createClaim(createValidDTO());

        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Prepare two concurrent requests
        InsuranceClaimDTO firstDTO = createValidDTO();
        firstDTO.setClaimNumber("CLM-IT-002");
        firstDTO.setClaimAmount(60000.0);

        InsuranceClaimDTO secondDTO = createValidDTO();
        secondDTO.setClaimNumber("CLM-IT-002");
        secondDTO.setClaimAmount(90000.0);

        // Create two worker threads
        ExecutorService executorService =
                Executors.newFixedThreadPool(2);

        // Synchronization controls
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {

            Future<String> firstResult =
                    (Future<String>) executorService.submit(() ->
			        executeConcurrentClaimCreation(
			                firstDTO,
			                readyLatch,
			                startLatch));

            Future<String> secondResult =
                    executorService.submit(() ->
                            executeConcurrentClaimCreation(
                                    secondDTO,
                                    readyLatch,
                                    startLatch));

            // Wait until both threads are ready
            assertThat(readyLatch.await(30, TimeUnit.SECONDS))
                    .as("Both worker threads should be ready")
                    .isTrue();

            // Release both threads
            startLatch.countDown();

            // Retrieve thread results
            List<String> results = Arrays.asList(
                    firstResult.get(120, TimeUnit.SECONDS),
                    secondResult.get(120, TimeUnit.SECONDS)
            );

            // Verify exactly one success and one duplicate rejection
            assertThat(results)
                    .containsExactlyInAnyOrder(
                            "SUCCESS",
                            "DUPLICATE"
                    );

            // Verify final database state
            assertThat(claimRepository.count())
                    .isEqualTo(2L);

            assertThat(insuranceRepository.count())
                    .isEqualTo(1L);

            Claim persistedClaim = claimRepository
                    .findByClaimNumberWithInsurance("CLM-IT-002")
                    .orElseThrow();

            // Either thread may win the race
            assertThat(persistedClaim.getClaimAmount())
                    .isIn(60000.0, 90000.0);

            System.out.println("Concurrent results: " + results);

            System.out.println(
                    "TC-M3-007: Concurrent duplicate claim prevented successfully!"
            );

        } finally {

            // Release waiting workers if setup fails
            startLatch.countDown();

            // Release thread resources
            executorService.shutdownNow();

            executorService.awaitTermination(
                    30, TimeUnit.SECONDS);
        }
    }

 // TC-M3-008
    @Test
    void shouldHandleConcurrentInsuranceCreation()
            throws Exception {

        // Arrange - Database must be empty
        assertThat(claimRepository.count())
                .isEqualTo(0L);

        assertThat(insuranceRepository.count())
                .isEqualTo(0L);

        // First claim request
        InsuranceClaimDTO firstDTO = createValidDTO();

        firstDTO.setClaimNumber("CLM-IT-001");
        firstDTO.setClaimAmount(50000.0);

        // Second claim request - Same insurance policy
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002");
        secondDTO.setClaimAmount(75000.0);

        ExecutorService executorService =
                Executors.newFixedThreadPool(2);

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {

            Future<Claim> firstResult =
                    executorService.submit(() ->
                            executeConcurrentInsuranceCreation(
                                    firstDTO,
                                    readyLatch,
                                    startLatch));

            Future<Claim> secondResult =
                    executorService.submit(() ->
                            executeConcurrentInsuranceCreation(
                                    secondDTO,
                                    readyLatch,
                                    startLatch));

            // Wait until both workers are ready
            assertThat(readyLatch.await(30, TimeUnit.SECONDS))
                    .as("Both worker threads should be ready")
                    .isTrue();

            // Start both requests
            startLatch.countDown();

            // Retrieve successfully created claims
            Claim firstClaim =
                    firstResult.get(180, TimeUnit.SECONDS);

            Claim secondClaim =
                    secondResult.get(180, TimeUnit.SECONDS);

            // Verify both claims succeeded
            assertThat(firstClaim).isNotNull();
            assertThat(secondClaim).isNotNull();

            assertThat(firstClaim.getClaimNumber())
                    .isEqualTo("CLM-IT-001");

            assertThat(secondClaim.getClaimNumber())
                    .isEqualTo("CLM-IT-002");

            // Verify database record counts
            assertThat(claimRepository.count())
                    .isEqualTo(2L);

            assertThat(insuranceRepository.count())
                    .isEqualTo(1L);

            // Retrieve the insurance policy
            Insurance insurance = insuranceRepository
                    .findByPolicyNumberAndInsuranceCompany(
                            "PN-IT-001",
                            "XYZ Insurance")
                    .orElseThrow();

            // Retrieve persisted claims
            Claim persistedFirstClaim = claimRepository
                    .findByClaimNumberWithInsurance("CLM-IT-001")
                    .orElseThrow();

            Claim persistedSecondClaim = claimRepository
                    .findByClaimNumberWithInsurance("CLM-IT-002")
                    .orElseThrow();

            // Verify both claims reference the same insurance
            assertThat(persistedFirstClaim.getInsurance()
                    .getInsuranceId())
                    .isEqualTo(insurance.getInsuranceId());

            assertThat(persistedSecondClaim.getInsurance()
                    .getInsuranceId())
                    .isEqualTo(insurance.getInsuranceId());

            // Verify claim amounts
            assertThat(persistedFirstClaim.getClaimAmount())
                    .isEqualTo(50000.0);

            assertThat(persistedSecondClaim.getClaimAmount())
                    .isEqualTo(75000.0);

            // Verify questionnaire creation for both claims
            verifyQuestionnaireCreation("CLM-IT-001");
            verifyQuestionnaireCreation("CLM-IT-002");

            System.out.println(
                    "First claim: " + firstClaim.getClaimNumber());

            System.out.println(
                    "Second claim: " + secondClaim.getClaimNumber());

            System.out.println(
                    "Shared insurance ID: " + insurance.getInsuranceId());

            System.out.println(
                    "TC-M3-008: Concurrent insurance creation handled successfully!");

        } finally {

            startLatch.countDown();

            executorService.shutdownNow();

            executorService.awaitTermination(
                    30, TimeUnit.SECONDS);
        }
    }

 // TC-M3-009
    @Test
    void shouldRejectClaimWhenInsuredNameDoesNotMatch() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Verify initial database state
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Arrange - Create conflicting request
        InsuranceClaimDTO conflictingDTO = createValidDTO();

        conflictingDTO.setClaimNumber("CLM-IT-002");
        conflictingDTO.setInsuredName("Different Patient");

        // Act and Assert - Verify business exception
        assertThatThrownBy(() ->
                claimCreationService.createClaim(conflictingDTO))
                .isInstanceOf(InsuranceConflictException.class)
                .hasMessageContaining(
                        "Insured name does not match the existing policy."
                );

        // Verify conflicting claim was not created
        assertThat(claimRepository.findById("CLM-IT-002"))
                .isEmpty();

        // Verify database record counts
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Retrieve original insurance
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        // Verify original insurance remains unchanged
        assertThat(persistedInsurance.getInsuredName())
                .isEqualTo("Integration Test Patient");

        assertThat(persistedInsurance.getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify original claim remains unchanged
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getInsurance()
                .getInsuranceId())
                .isEqualTo(originalInsuranceId);

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        System.out.println(
                "TC-M3-009: Insured name conflict rejected successfully!"
        );
    }

 // TC-M3-010
    @Test
    void shouldRejectClaimWhenPremiumAmountDoesNotMatch() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Create conflicting claim request
        InsuranceClaimDTO conflictingDTO = createValidDTO();

        conflictingDTO.setClaimNumber("CLM-IT-002");
        conflictingDTO.setPremiumAmount(15000.0);

        // Act and Assert - Verify exception
        assertThatThrownBy(() ->
                claimCreationService.createClaim(conflictingDTO))
                .isInstanceOf(InsuranceConflictException.class)
                .hasMessageContaining(
                        "Premium amount does not match the existing policy."
                );

        // Verify conflicting claim was not created
        assertThat(claimRepository.findById("CLM-IT-002"))
                .isEmpty();

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Retrieve original insurance
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        // Verify original premium remains unchanged
        assertThat(persistedInsurance.getPremiumAmount())
                .isEqualTo(12000.0);

        assertThat(persistedInsurance.getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify original claim remains unchanged
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-010: Premium amount conflict rejected successfully!"
        );
    }

 // TC-M3-011
    @Test
    void shouldRejectClaimWhenPolicyDateDoesNotMatch() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Create conflicting claim request
        InsuranceClaimDTO conflictingDTO = createValidDTO();

        conflictingDTO.setClaimNumber("CLM-IT-002");
        conflictingDTO.setPolicyDate(
                Date.valueOf("2026-02-01"));

        // Act and Assert - Verify exception
        assertThatThrownBy(() ->
                claimCreationService.createClaim(conflictingDTO))
                .isInstanceOf(InsuranceConflictException.class)
                .hasMessageContaining(
                        "Policy date does not match the existing policy."
                );

        // Verify conflicting claim was not created
        assertThat(claimRepository.findById("CLM-IT-002"))
                .isEmpty();

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Retrieve original insurance
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        // Verify original policy date remains unchanged
        assertThat(persistedInsurance.getPolicyDate().toLocalDate())
                .isEqualTo(Date.valueOf("2026-01-01").toLocalDate());

        assertThat(persistedInsurance.getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify original claim remains unchanged
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-011: Policy date conflict rejected successfully!"
        );
    }

 // TC-M3-012
    @Test
    void shouldRejectClaimWhenInsuranceTypeDoesNotMatch() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Create conflicting claim request
        InsuranceClaimDTO conflictingDTO = createValidDTO();

        conflictingDTO.setClaimNumber("CLM-IT-002");
        conflictingDTO.setInsuranceType("Reimbursement");

        // Act and Assert - Verify exception
        assertThatThrownBy(() ->
                claimCreationService.createClaim(conflictingDTO))
                .isInstanceOf(InsuranceConflictException.class)
                .hasMessageContaining(
                        "Insurance type does not match the existing policy."
                );

        // Verify conflicting claim was not created
        assertThat(claimRepository.findById("CLM-IT-002"))
                .isEmpty();

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Retrieve original insurance
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        // Verify original insurance type remains unchanged
        assertThat(persistedInsurance.getInsuranceType())
                .isEqualTo("Cashless");

        assertThat(persistedInsurance.getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify original claim remains unchanged
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-012: Insurance type conflict rejected successfully!"
        );
    }

 // TC-M3-013
    @Test
    void shouldAcceptInsuranceTypeWithDifferentCase() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Create second claim with uppercase insurance type
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002");
        secondDTO.setInsuranceType("CASHLESS");
        secondDTO.setClaimAmount(75000.0);

        // Act
        Claim secondClaim =
                claimCreationService.createClaim(secondDTO);

        // Verify second claim creation
        assertThat(secondClaim).isNotNull();

        assertThat(secondClaim.getClaimNumber())
                .isEqualTo("CLM-IT-002");

        // Verify existing insurance is reused
        assertThat(secondClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(2L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify original insurance type remains unchanged
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        assertThat(persistedInsurance.getInsuranceType())
                .isEqualTo("Cashless");

        // Verify persisted second claim
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-002")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(75000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-013: Case-insensitive insurance type accepted successfully!"
        );
    }

 // TC-M3-014
    @Test
    void shouldAcceptExistingInsuranceWithNullInsuranceType() {

        // Arrange - Create original claim
        InsuranceClaimDTO firstDTO = createValidDTO();

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Retrieve existing insurance
        Insurance existingInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        // Simulate legacy insurance record
        existingInsurance.setInsuranceType(null);

        insuranceRepository.saveAndFlush(existingInsurance);

        // Verify legacy insurance type is NULL
        Insurance legacyInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        assertThat(legacyInsurance.getInsuranceType())
                .isNull();

        // Prepare second claim
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002");
        secondDTO.setInsuranceType("Cashless");
        secondDTO.setClaimAmount(75000.0);

        // Act
        Claim secondClaim =
                claimCreationService.createClaim(secondDTO);

        // Verify claim creation
        assertThat(secondClaim).isNotNull();

        assertThat(secondClaim.getClaimNumber())
                .isEqualTo("CLM-IT-002");

        // Verify legacy insurance is reused
        assertThat(secondClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(2L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify legacy insurance remains unchanged
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        assertThat(persistedInsurance.getInsuranceType())
                .isNull();

        // Verify persisted second claim
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-002")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(75000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-014: Legacy NULL insurance type accepted successfully!"
        );
    }

 // TC-M3-015
    @Test
    void shouldTrimPolicyNumberAndInsuranceCompany() {

        // Arrange - Create claim with whitespace
        InsuranceClaimDTO firstDTO = createValidDTO();

        firstDTO.setPolicyNumber("  PN-IT-001  ");
        firstDTO.setInsuranceCompany("  XYZ Insurance  ");

        Claim originalClaim =
                claimCreationService.createClaim(firstDTO);

        int originalInsuranceId =
                originalClaim.getInsurance().getInsuranceId();

        // Verify normalized insurance values
        Insurance persistedInsurance = insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-001",
                        "XYZ Insurance")
                .orElseThrow();

        assertThat(persistedInsurance.getPolicyNumber())
                .isEqualTo("PN-IT-001");

        assertThat(persistedInsurance.getInsuranceCompany())
                .isEqualTo("XYZ Insurance");

        assertThat(persistedInsurance.getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Create second claim without whitespace
        InsuranceClaimDTO secondDTO = createValidDTO();

        secondDTO.setClaimNumber("CLM-IT-002");
        secondDTO.setClaimAmount(75000.0);

        // Act
        Claim secondClaim =
                claimCreationService.createClaim(secondDTO);

        // Verify existing insurance is reused
        assertThat(secondClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(2L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify persisted second claim
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-002")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(75000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(originalInsuranceId);

        System.out.println(
                "TC-M3-015: Policy number and insurance company normalized successfully!"
        );
    }

    private InsuranceClaimDTO createValidDTO() {

        InsuranceClaimDTO dto = new InsuranceClaimDTO();

        dto.setClaimNumber("CLM-IT-001");
        dto.setPolicyNumber("PN-IT-001");
        dto.setInsuranceType("Cashless");
        dto.setInsuredName("Integration Test Patient");
        dto.setInsuranceCompany("XYZ Insurance");
        dto.setPremiumAmount(12000.0);
        dto.setClaimAmount(50000.0);
        dto.setPolicyDate(Date.valueOf("2026-01-01"));
        dto.setClaimDate(Date.valueOf("2026-12-18"));
        dto.setAssignedTo("Test Investigator");

        return dto;
    }

    private Claim executeConcurrentInsuranceCreation(
            InsuranceClaimDTO dto,
            CountDownLatch readyLatch,
            CountDownLatch startLatch)
            throws InterruptedException {

        readyLatch.countDown();

        if (!startLatch.await(30, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Timed out waiting for concurrent start signal");
        }

        return claimService.createClaim(dto);
    }

    private void verifyQuestionnaireCreation(String claimNumber) {

        Map<String, String> expectedPayload =
                Map.of("claimNumber", claimNumber);

        verify(familyDoctorFeignClient, times(1))
                .createFamilyDoctorQuestionnaire(expectedPayload);

        verify(treatingDoctorFeignClient, times(1))
                .createTreatingDoctor(expectedPayload);

        verify(insuredQuestionnaireFeignClient, times(1))
                .createInsuredQuestionnaire(expectedPayload);
    }

    private String executeConcurrentClaimCreation(
            InsuranceClaimDTO dto,
            CountDownLatch readyLatch,
            CountDownLatch startLatch) throws InterruptedException {

        // Notify that the worker is ready
        readyLatch.countDown();

        // Wait for the common start signal
        if (!startLatch.await(30, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Timed out waiting for concurrent start signal"
            );
        }

        try {

            claimCreationService.createClaim(dto);

            return "SUCCESS";

        } catch (DuplicateClaimException exception) {

            return "DUPLICATE";
        }
    }

 // TC-WF-001
    @Test
    void shouldInvokeAllQuestionnaireServicesAfterClaimCreation() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        // Act - Call outer workflow service
        Claim savedClaim = claimService.createClaim(dto);

        // Verify successful claim creation
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify database persistence
        assertThat(claimRepository.findById("CLM-IT-001"))
                .isPresent();

        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify all three Feign client invocations
        verifyQuestionnaireCreation("CLM-IT-001");

        // Verify no unexpected Feign invocations
        verifyNoMoreInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-001: All questionnaire services invoked successfully!"
        );
    }

 // TC-WF-002
    @Test
    @SuppressWarnings("unchecked")
    void shouldSendCorrectPayloadToAllQuestionnaireServices() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Create argument captors
        ArgumentCaptor<Map<String, String>> familyCaptor =
                ArgumentCaptor.forClass(Map.class);

        ArgumentCaptor<Map<String, String>> treatingCaptor =
                ArgumentCaptor.forClass(Map.class);

        ArgumentCaptor<Map<String, String>> insuredCaptor =
                ArgumentCaptor.forClass(Map.class);

        // Capture Family Doctor payload
        verify(familyDoctorFeignClient, times(1))
                .createFamilyDoctorQuestionnaire(
                        familyCaptor.capture());

        // Capture Treating Doctor payload
        verify(treatingDoctorFeignClient, times(1))
                .createTreatingDoctor(
                        treatingCaptor.capture());

        // Capture Insured Questionnaire payload
        verify(insuredQuestionnaireFeignClient, times(1))
                .createInsuredQuestionnaire(
                        insuredCaptor.capture());

        // Prepare expected payload
        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // Verify all captured payloads
        assertThat(familyCaptor.getValue())
                .isEqualTo(expectedPayload);

        assertThat(treatingCaptor.getValue())
                .isEqualTo(expectedPayload);

        assertThat(insuredCaptor.getValue())
                .isEqualTo(expectedPayload);

        // Verify claim persistence
        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        assertThat(claimRepository.findById("CLM-IT-001"))
                .isPresent();

        // Print captured payloads
        System.out.println(
                "Family Doctor payload: " + familyCaptor.getValue());

        System.out.println(
                "Treating Doctor payload: " + treatingCaptor.getValue());

        System.out.println(
                "Insured payload: " + insuredCaptor.getValue());

        System.out.println(
                "TC-WF-002: All questionnaire payloads verified successfully!"
        );
    }

 // TC-WF-003
    @Test
    void shouldContinueWorkflowWhenFamilyDoctorServiceFails() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // Simulate Family Doctor service failure
        when(familyDoctorFeignClient
                .createFamilyDoctorQuestionnaire(expectedPayload))
                .thenThrow(new RuntimeException(
                        "Family Doctor service unavailable"));

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Verify claim creation succeeds
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify database persistence
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify failed service was invoked
        verify(familyDoctorFeignClient, times(1))
                .createFamilyDoctorQuestionnaire(expectedPayload);

        // Verify remaining services were invoked
        verify(treatingDoctorFeignClient, times(1))
                .createTreatingDoctor(expectedPayload);

        verify(insuredQuestionnaireFeignClient, times(1))
                .createInsuredQuestionnaire(expectedPayload);

        verifyNoMoreInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-003: Workflow continued despite Family Doctor service failure!"
        );
    }

 // TC-WF-004
    @Test
    void shouldContinueWorkflowWhenTreatingDoctorServiceFails() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // Simulate Treating Doctor service failure
        when(treatingDoctorFeignClient
                .createTreatingDoctor(expectedPayload))
                .thenThrow(new RuntimeException(
                        "Treating Doctor service unavailable"));

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Verify claim creation succeeds
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify database persistence
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify all three Feign client invocations
        verifyQuestionnaireCreation("CLM-IT-001");

        // Verify no unexpected invocations
        verifyNoMoreInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-004: Workflow continued despite Treating Doctor service failure!"
        );
    }

 // TC-WF-005
    @Test
    void shouldContinueWorkflowWhenInsuredServiceFails() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // Simulate Insured Questionnaire service failure
        when(insuredQuestionnaireFeignClient
                .createInsuredQuestionnaire(expectedPayload))
                .thenThrow(new RuntimeException(
                        "Insured Questionnaire service unavailable"));

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Verify claim creation succeeds
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify database persistence
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify all three Feign client invocations
        verifyQuestionnaireCreation("CLM-IT-001");

        // Verify no unexpected invocations
        verifyNoMoreInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-005: Workflow completed despite Insured Questionnaire service failure!"
        );
    }

 // TC-WF-006
    @Test
    void shouldPersistClaimWhenAllQuestionnaireServicesFail() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // Simulate Family Doctor service failure
        when(familyDoctorFeignClient
                .createFamilyDoctorQuestionnaire(expectedPayload))
                .thenThrow(new RuntimeException(
                        "Family Doctor service unavailable"));

        // Simulate Treating Doctor service failure
        when(treatingDoctorFeignClient
                .createTreatingDoctor(expectedPayload))
                .thenThrow(new RuntimeException(
                        "Treating Doctor service unavailable"));

        // Simulate Insured Questionnaire service failure
        when(insuredQuestionnaireFeignClient
                .createInsuredQuestionnaire(expectedPayload))
                .thenThrow(new RuntimeException(
                        "Insured Questionnaire service unavailable"));

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Verify claim creation succeeds
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify database persistence
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        assertThat(persistedClaim.getInsurance().getInsuranceId())
                .isEqualTo(savedClaim.getInsurance().getInsuranceId());

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify all three services were attempted
        verifyQuestionnaireCreation("CLM-IT-001");

        verifyNoMoreInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-006: Claim persisted despite all questionnaire service failures!"
        );
    }

 // TC-WF-007
    @Test
    void shouldNotInvokeQuestionnaireServicesForDuplicateClaim() {

        // Arrange - Create original claim directly
        InsuranceClaimDTO firstDTO = createValidDTO();

        claimCreationService.createClaim(firstDTO);

        // Verify no questionnaire services were invoked
        verifyNoInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        // Prepare duplicate claim
        InsuranceClaimDTO duplicateDTO = createValidDTO();

        duplicateDTO.setPolicyNumber("PN-IT-002");
        duplicateDTO.setClaimAmount(90000.0);

        // Act and Assert - Call outer workflow service
        assertThatThrownBy(() ->
                claimService.createClaim(duplicateDTO))
                .isInstanceOf(DuplicateClaimException.class)
                .hasMessageContaining(
                        "Claim already exists with claim number: CLM-IT-001"
                );

        // Verify no questionnaire services were invoked
        verifyNoInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        // Verify database consistency
        assertThat(claimRepository.count())
                .isEqualTo(1L);

        assertThat(insuranceRepository.count())
                .isEqualTo(1L);

        // Verify no additional insurance was created
        assertThat(insuranceRepository
                .findByPolicyNumberAndInsuranceCompany(
                        "PN-IT-002", "XYZ Insurance"))
                .isEmpty();

        // Verify original claim remains unchanged
        Claim persistedClaim = claimRepository
                .findByClaimNumberWithInsurance("CLM-IT-001")
                .orElseThrow();

        assertThat(persistedClaim.getClaimAmount())
                .isEqualTo(50000.0);

        System.out.println(
                "TC-WF-007: Duplicate claim rejected without Feign invocations!"
        );
    }

 // TC-WF-011
    @Test
    void shouldCommitClaimBeforeInvokingQuestionnaireServices() {

        // Arrange
        InsuranceClaimDTO dto = createValidDTO();

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // Verify database state when first Feign client is invoked
        when(familyDoctorFeignClient
                .createFamilyDoctorQuestionnaire(expectedPayload))
                .thenAnswer(invocation -> {

                    // Verify no active transaction
                    assertThat(TransactionSynchronizationManager
                            .isActualTransactionActive())
                            .isFalse();

                    // Verify committed claim and insurance records
                    Long committedRecords = jdbcTemplate.queryForObject(
                            """
                            SELECT COUNT(*)
                            FROM claim c
                            INNER JOIN insurance i
                                ON c.insurance_id = i.insurance_id
                            WHERE c.claim_number = ?
                            """,
                            Long.class,
                            "CLM-IT-001"
                    );

                    assertThat(committedRecords).isEqualTo(1L);

                    return null;
                });

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Assert
        assertThat(savedClaim).isNotNull();

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        assertThat(claimRepository.count()).isEqualTo(1L);
        assertThat(insuranceRepository.count()).isEqualTo(1L);

        // Verify all questionnaire service invocations
        verifyQuestionnaireCreation("CLM-IT-001");

        verifyNoMoreInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-011: Database commit verified before Feign invocation!"
        );
    }
}