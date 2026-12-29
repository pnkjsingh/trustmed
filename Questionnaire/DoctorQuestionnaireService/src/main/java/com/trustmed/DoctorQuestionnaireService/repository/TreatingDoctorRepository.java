package com.trustmed.DoctorQuestionnaireService.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trustmed.DoctorQuestionnaireService.entity.TreatingDoctor;

@Service
public interface TreatingDoctorRepository extends JpaRepository<TreatingDoctor, Integer> {

	@Transactional(readOnly = true)
	Optional<TreatingDoctor> findByClaimNumber(String claimNumber);
}