package com.trustmed.DoctorQuestionnaireService.repositort;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.trustmed.DoctorQuestionnaireService.model.TreatingDoctor;

@Service
public interface TreatingDoctorRepository extends JpaRepository<TreatingDoctor, Integer> {

	Optional<TreatingDoctor> findByClaimNumber(String claimNumber);

}