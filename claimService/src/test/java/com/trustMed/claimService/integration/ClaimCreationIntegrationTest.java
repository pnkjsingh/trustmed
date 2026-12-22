package com.trustMed.claimService.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Date;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.bean.Insurance;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;
import com.trustMed.claimService.repository.ClaimRepository;
import com.trustMed.claimService.repository.InsuranceRepository;
import com.trustMed.claimService.service.impl.ClaimCreationService;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Tag("testcontainers")
class ClaimCreationIntegrationTest {

	// Temporary MySQL database
	@Container
	static final MySQLContainer<?> mysql =
			new MySQLContainer<>("mysql:8.0.31")
			.withDatabaseName("trustmed_test")
			.withUsername("test")
			.withPassword("test")
			.withStartupTimeoutSeconds(600);

	// Override datasource configuration
	@DynamicPropertySource
	static void configureDatabase(DynamicPropertyRegistry registry) {

		registry.add("spring.datasource.url", mysql::getJdbcUrl);
		registry.add("spring.datasource.username", mysql::getUsername);
		registry.add("spring.datasource.password", mysql::getPassword);
	}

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

	// TC-M3-001
	@Test
	void shouldCreateClaimWithNewInsurance() {

		// Arrange
		InsuranceClaimDTO dto = createValidDTO();

		// Act
		Claim savedClaim = claimCreationService.createClaim(dto);

		// Assert claim creation
		assertThat(savedClaim).isNotNull();
		assertThat(savedClaim.getClaimNumber())
			.isEqualTo("CLM-IT-001");

		// Verify insurance in the database
		Insurance insurance = insuranceRepository
				.findByPolicyNumberAndInsuranceCompany(
						"PN-IT-001", "XYZ Insurance")
				.orElseThrow();

		assertThat(insurance.getInsuranceId()).isPositive();

		// Verify committed claim in the database
		Claim persistedClaim = claimRepository
				.findByClaimNumberWithInsurance("CLM-IT-001")
				.orElseThrow();

		assertThat(persistedClaim.getClaimAmount())
				.isEqualTo(50000.0);

		assertThat(persistedClaim.getInsurance().getInsuranceId())
				.isEqualTo(insurance.getInsuranceId());

		// Verify record counts in the fresh test database
		assertThat(claimRepository.count()).isEqualTo(1L);
		assertThat(insuranceRepository.count()).isEqualTo(1L);
	}

	// Reusable test data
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
}