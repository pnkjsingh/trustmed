package com.trustmed.DoctorQuestionnaireService.dto;

import com.trustmed.DoctorQuestionnaireService.entity.TreatingDoctor;

public record TreatingDoctorCreationResult(
		TreatingDoctor questionnaire, boolean created) {
}