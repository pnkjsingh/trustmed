package com.trustmed.DoctorQuestionnaireService.repositort;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trustmed.DoctorQuestionnaireService.model.FamilyDoctorQuestionnaire;

public interface FamilyDoctorRepository extends JpaRepository<FamilyDoctorQuestionnaire, Integer> {
	
	Optional<FamilyDoctorQuestionnaire> findByClaimNumber(String claimNumber);

}
