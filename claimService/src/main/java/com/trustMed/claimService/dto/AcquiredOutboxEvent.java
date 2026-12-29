package com.trustMed.claimService.dto;

import com.trustMed.claimService.enums.QuestionnaireType;

public record AcquiredOutboxEvent(
        Long eventId,
        String claimNumber,
        QuestionnaireType questionnaireType,
        String lockToken,
        int retryCount
) {
}