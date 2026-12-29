package com.trustMed.claimService.integration.unit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.dto.OutboxDispatchResult;
import com.trustMed.claimService.enums.QuestionnaireType;
import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxDispatcher;

import feign.FeignException;

@ExtendWith(MockitoExtension.class)
class QuestionnaireOutboxDispatcherTest {

    private static final String CLAIM_NUMBER = "CLM98992";

    private static final Map<String, String> REQUEST =
            Map.of("claimNumber", CLAIM_NUMBER);


    @Mock
    private InsuredQuestionnaireFeignClient insuredClient;

    @Mock
    private FamilyDoctorFeignClient familyDoctorClient;

    @Mock
    private TreatingDoctorFeignClient treatingDoctorClient;

    @InjectMocks
    private QuestionnaireOutboxDispatcher dispatcher;


    // 1. Route insured questionnaire and handle HTTP 201.
    @Test
    void shouldDispatchInsuredQuestionnaire() {

        doReturn(ResponseEntity.status(201).build())
                .when(insuredClient)
                .createInsuredQuestionnaire(REQUEST);

        OutboxDispatchResult result = dispatcher.dispatch(
                createEvent(QuestionnaireType.INSURED));

        assertTrue(result.successful());
        assertFalse(result.retryable());
        assertNull(result.errorMessage());

        verify(insuredClient)
                .createInsuredQuestionnaire(REQUEST);

        verifyNoInteractions(
                familyDoctorClient, treatingDoctorClient);
    }


    // 2. Route family doctor questionnaire and handle HTTP 200.
    @Test
    void shouldDispatchFamilyDoctorQuestionnaire() {

        doReturn(ResponseEntity.ok().build())
                .when(familyDoctorClient)
                .createFamilyDoctorQuestionnaire(REQUEST);

        OutboxDispatchResult result = dispatcher.dispatch(
                createEvent(QuestionnaireType.FAMILY_DOCTOR));

        assertTrue(result.successful());
        assertFalse(result.retryable());
        assertNull(result.errorMessage());

        verify(familyDoctorClient)
                .createFamilyDoctorQuestionnaire(REQUEST);

        verifyNoInteractions(
                insuredClient, treatingDoctorClient);
    }


    // 3. Route treating doctor questionnaire.
    @Test
    void shouldDispatchTreatingDoctorQuestionnaire() {

        doReturn(ResponseEntity.status(201).build())
                .when(treatingDoctorClient)
                .createTreatingDoctor(REQUEST);

        OutboxDispatchResult result = dispatcher.dispatch(
                createEvent(QuestionnaireType.TREATING_DOCTOR));

        assertTrue(result.successful());
        assertFalse(result.retryable());
        assertNull(result.errorMessage());

        verify(treatingDoctorClient)
                .createTreatingDoctor(REQUEST);

        verifyNoInteractions(
                insuredClient, familyDoctorClient);
    }


    // 4. Retryable HTTP and connection failures.
    @ParameterizedTest
    @ValueSource(ints = {
            -1, 408, 429, 500, 502, 503, 504
    })
    void shouldRetryTemporaryFailures(int statusCode) {

        FeignException exception = mock(FeignException.class);

        when(exception.status()).thenReturn(statusCode);

        doThrow(exception)
                .when(insuredClient)
                .createInsuredQuestionnaire(REQUEST);

        OutboxDispatchResult result = dispatcher.dispatch(
                createEvent(QuestionnaireType.INSURED));

        assertFalse(result.successful());
        assertTrue(result.retryable());
        assertNotNull(result.errorMessage());

        verify(insuredClient, times(1))
                .createInsuredQuestionnaire(REQUEST);

        verifyNoInteractions(
                familyDoctorClient, treatingDoctorClient);
    }


    // 5. Permanent HTTP failures.
    @ParameterizedTest
    @ValueSource(ints = {
            400, 401, 403, 404, 409
    })
    void shouldNotRetryPermanentFailures(int statusCode) {

        FeignException exception = mock(FeignException.class);

        when(exception.status()).thenReturn(statusCode);

        doThrow(exception)
                .when(insuredClient)
                .createInsuredQuestionnaire(REQUEST);

        OutboxDispatchResult result = dispatcher.dispatch(
                createEvent(QuestionnaireType.INSURED));

        assertFalse(result.successful());
        assertFalse(result.retryable());
        assertNotNull(result.errorMessage());

        verify(insuredClient, times(1))
                .createInsuredQuestionnaire(REQUEST);
    }


    // 6. Handle unexpected HTTP response.
    @Test
    void shouldRetryUnexpectedHttpResponse() {

        doReturn(ResponseEntity.status(202).build())
                .when(insuredClient)
                .createInsuredQuestionnaire(REQUEST);

        OutboxDispatchResult result = dispatcher.dispatch(
                createEvent(QuestionnaireType.INSURED));

        assertFalse(result.successful());
        assertTrue(result.retryable());

        assertEquals(
                "Unexpected HTTP response: 202",
                result.errorMessage());
    }


    private AcquiredOutboxEvent createEvent(
            QuestionnaireType type) {

        return new AcquiredOutboxEvent(
                1L,
                CLAIM_NUMBER,
                type,
                UUID.randomUUID().toString(),
                0
        );
    }
}