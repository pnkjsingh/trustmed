package com.trustMed.insuredServices.dto;

import com.trustMed.insuredServices.entity.InsuredQuestionnaire;

public record QuestionnaireCreationResult(
		InsuredQuestionnaire questionnaire, boolean created) {

}