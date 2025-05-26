package com.trustmed.DoctorQuestionnaireService.repositort;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trustmed.DoctorQuestionnaireService.model.InsuredQuestionnaire;

public interface InsuredQuestionnaireRepository extends JpaRepository<InsuredQuestionnaire, Integer> {

	Optional<InsuredQuestionnaire> findByClaimNumber(String claimNumber);

}
