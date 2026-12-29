package com.trustMed.familyDoctorQuestionnaire.dto;

import com.trustMed.familyDoctorQuestionnaire.entity.FamilyDoctorQuestionnaire;

public record FamilyDoctorCreationResult(
		FamilyDoctorQuestionnaire questionnaire,boolean created){
}