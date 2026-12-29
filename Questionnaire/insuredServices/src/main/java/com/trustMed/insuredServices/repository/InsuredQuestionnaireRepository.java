package com.trustMed.insuredServices.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.insuredServices.entity.InsuredQuestionnaire;

@Repository
public interface InsuredQuestionnaireRepository extends JpaRepository<InsuredQuestionnaire, Integer> {

	@Transactional(readOnly = true)
	Optional<InsuredQuestionnaire> findByClaimNumber(String claimNumber);
}
