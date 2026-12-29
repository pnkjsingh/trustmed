package com.trustMed.familyDoctorQuestionnaire.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.familyDoctorQuestionnaire.entity.FamilyDoctorQuestionnaire;

@Repository
public interface FamilyDoctorRepository extends JpaRepository<FamilyDoctorQuestionnaire, Integer> {

	@Transactional(readOnly = true)
	Optional<FamilyDoctorQuestionnaire> findByClaimNumber(String claimNumber);
}