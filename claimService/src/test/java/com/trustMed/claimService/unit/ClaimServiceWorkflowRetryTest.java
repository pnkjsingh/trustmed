package com.trustMed.claimService.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.exception.ConcurrentInsuranceCreationException;
import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;
import com.trustMed.claimService.service.impl.ClaimCreationService;
import com.trustMed.claimService.service.impl.ClaimServiceImpl;

@ExtendWith(MockitoExtension.class)
class ClaimServiceWorkflowRetryTest {

    @Mock
    private ClaimCreationService claimCreationService;

    @Mock
    private FamilyDoctorFeignClient familyDoctorFeignClient;

    @Mock
    private TreatingDoctorFeignClient treatingDoctorFeignClient;

    @Mock
    private InsuredQuestionnaireFeignClient insuredQuestionnaireFeignClient;

    @InjectMocks
    private ClaimServiceImpl claimService;

    // TC-WF-008
    @Test
    void shouldRetryAndSucceedOnSecondAttempt() {

        // Arrange
        InsuranceClaimDTO dto = new InsuranceClaimDTO();
        dto.setClaimNumber("CLM-IT-001");

        Claim expectedClaim = new Claim();
        expectedClaim.setClaimNumber("CLM-IT-001");

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // First attempt fails, second succeeds
        when(claimCreationService.createClaim(dto))
                .thenThrow(new ConcurrentInsuranceCreationException(
                        "Concurrent insurance policy creation detected.",
                        new RuntimeException("Duplicate insurance policy")))
                .thenReturn(expectedClaim);

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Assert
        assertThat(savedClaim).isSameAs(expectedClaim);

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify exactly two attempts
        verify(claimCreationService, times(2))
                .createClaim(dto);

        // Verify questionnaires created only once
        verify(familyDoctorFeignClient, times(1))
                .createFamilyDoctorQuestionnaire(expectedPayload);

        verify(treatingDoctorFeignClient, times(1))
                .createTreatingDoctor(expectedPayload);

        verify(insuredQuestionnaireFeignClient, times(1))
                .createInsuredQuestionnaire(expectedPayload);

        verifyNoMoreInteractions(
                claimCreationService,
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-008: Claim creation succeeded on second attempt!"
        );
    }

 // TC-WF-009
    @Test
    void shouldRetryAndSucceedOnThirdAttempt() {

        // Arrange
        InsuranceClaimDTO dto = new InsuranceClaimDTO();
        dto.setClaimNumber("CLM-IT-001");

        Claim expectedClaim = new Claim();
        expectedClaim.setClaimNumber("CLM-IT-001");

        Map<String, String> expectedPayload =
                Map.of("claimNumber", "CLM-IT-001");

        // First two attempts fail, third succeeds
        when(claimCreationService.createClaim(dto))
                .thenThrow(new ConcurrentInsuranceCreationException(
                        "First concurrent insurance creation failure",
                        new RuntimeException("Duplicate insurance policy")))
                .thenThrow(new ConcurrentInsuranceCreationException(
                        "Second concurrent insurance creation failure",
                        new RuntimeException("Duplicate insurance policy")))
                .thenReturn(expectedClaim);

        // Act
        Claim savedClaim = claimService.createClaim(dto);

        // Assert
        assertThat(savedClaim).isSameAs(expectedClaim);

        assertThat(savedClaim.getClaimNumber())
                .isEqualTo("CLM-IT-001");

        // Verify exactly three attempts
        verify(claimCreationService, times(3))
                .createClaim(dto);

        // Verify questionnaire invocations
        verify(familyDoctorFeignClient, times(1))
                .createFamilyDoctorQuestionnaire(expectedPayload);

        verify(treatingDoctorFeignClient, times(1))
                .createTreatingDoctor(expectedPayload);

        verify(insuredQuestionnaireFeignClient, times(1))
                .createInsuredQuestionnaire(expectedPayload);

        verifyNoMoreInteractions(
                claimCreationService,
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        System.out.println(
                "TC-WF-009: Claim creation succeeded on third attempt!"
        );
    }

 // TC-WF-010
    @Test
    void shouldThrowExceptionAfterMaximumRetryAttempts() {

        // Arrange
        InsuranceClaimDTO dto = new InsuranceClaimDTO();
        dto.setClaimNumber("CLM-IT-001");

        ConcurrentInsuranceCreationException expectedException =
                new ConcurrentInsuranceCreationException(
                        "Concurrent insurance policy creation detected.",
                        new RuntimeException("Duplicate insurance policy"));

        // All attempts fail
        when(claimCreationService.createClaim(dto))
                .thenThrow(expectedException);

        // Act and Assert
        assertThatThrownBy(() -> claimService.createClaim(dto))
                .isInstanceOf(ConcurrentInsuranceCreationException.class)
                .isSameAs(expectedException)
                .hasMessageContaining(
                        "Concurrent insurance policy creation detected.");

        // Verify exactly three attempts
        verify(claimCreationService, times(3))
                .createClaim(dto);

        // Verify no questionnaire services were invoked
        verifyNoInteractions(
                familyDoctorFeignClient,
                treatingDoctorFeignClient,
                insuredQuestionnaireFeignClient
        );

        // Verify no additional retry attempts
        verifyNoMoreInteractions(claimCreationService);

        System.out.println(
                "TC-WF-010: Maximum retry attempts exhausted successfully!"
        );
    }
}