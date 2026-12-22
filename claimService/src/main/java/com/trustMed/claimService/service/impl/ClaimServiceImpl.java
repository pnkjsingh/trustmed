package com.trustMed.claimService.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.dto.ClaimResponseDTO;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.exception.ConcurrentInsuranceCreationException;
import com.trustMed.claimService.exception.NotFoundException;

import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;
import com.trustMed.claimService.mapper.ClaimMapper;
import com.trustMed.claimService.repository.ClaimRepository;
import com.trustMed.claimService.service.ClaimService;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimServiceImpl implements ClaimService {

	private static final Logger log =
			LoggerFactory.getLogger(ClaimServiceImpl.class);

	private final ClaimMapper claimMapper;

	private final ClaimRepository claimRepository;

	private final ClaimCreationService claimCreationService;

	private final InsuredQuestionnaireFeignClient
			insuredQuestionnaireFeignClient;

	private final FamilyDoctorFeignClient
			familyDoctorFeignClient;

	private final TreatingDoctorFeignClient
			treatingDoctorFeignClient;

	public ClaimServiceImpl(
			ClaimRepository claimRepository,
			ClaimCreationService claimCreationService,
			InsuredQuestionnaireFeignClient insuredQuestionnaireFeignClient,
			FamilyDoctorFeignClient familyDoctorFeignClient,
			TreatingDoctorFeignClient treatingDoctorFeignClient,
			ClaimMapper claimMapper) {

		this.claimRepository = claimRepository;

		this.claimCreationService = claimCreationService;

		this.insuredQuestionnaireFeignClient =
				insuredQuestionnaireFeignClient;

		this.familyDoctorFeignClient =
				familyDoctorFeignClient;

		this.treatingDoctorFeignClient =
				treatingDoctorFeignClient;

		this.claimMapper = claimMapper;
	}

	@Override
	@Transactional(propagation = Propagation.NEVER)
	public Claim createClaim(InsuranceClaimDTO dto) {

		final int maxAttempts = 3;
		for (int attempt = 1; attempt <= maxAttempts; attempt++) {

			Claim savedClaim;
			try {
				// Each attempt uses a fresh transaction.
				savedClaim = claimCreationService.createClaim(dto);

			} catch (ConcurrentInsuranceCreationException exception) {
				log.warn(
						"Concurrent insurance creation detected "
						+ "for claim: {}. Attempt: {}/{}",
						dto.getClaimNumber(), attempt, maxAttempts
				);

				if (attempt == maxAttempts) {
					log.error(
							"Insurance creation retries exhausted "
							+ "for claim: {}", dto.getClaimNumber()
					);
					throw exception;
				}
				continue;
			}
			// Called only after successful database commit.
			createQuestionnaires(savedClaim.getClaimNumber());
			return savedClaim;
		}
		throw new IllegalStateException(
				"Claim creation retry loop exited unexpectedly."
		);
	}

	@Override
	public Claim save(Claim claim) {

		// Legacy method retained for compatibility
		Claim savedClaim = claimRepository.save(claim);

		createQuestionnaires(savedClaim.getClaimNumber());

		return savedClaim;
	}

	// Remote questionnaire creation
	private void createQuestionnaires(String claimNumber) {

		Map<String, String> payload = new HashMap<>();

		payload.put("claimNumber", claimNumber);

		// Family Doctor Questionnaire
		try {

			familyDoctorFeignClient
				.createFamilyDoctorQuestionnaire(payload);

			log.info(
				"Family doctor questionnaire created for claim: {}",
				claimNumber
			);

		} catch (Exception e) {

			log.error(
				"Family doctor questionnaire creation failed for claim: {}",
				claimNumber,e);
		}

		// Treating Doctor Questionnaire
		try {

			treatingDoctorFeignClient
					.createTreatingDoctor(payload);

			log.info(
				"Treating doctor questionnaire created for claim: {}",
				claimNumber
			);

		} catch (Exception e) {

			log.error(
				"Treating doctor questionnaire creation failed for claim: {}",
				claimNumber,e);
		}

		// Insured Questionnaire
		try {
			insuredQuestionnaireFeignClient
					.createInsuredQuestionnaire(payload);

			log.info(
				"Insured questionnaire created for claim: {}",
				claimNumber
			);

		} catch (Exception e) {

			log.error(
				"Insured questionnaire creation failed for claim: {}",
				claimNumber,e);
		}
	}

	@Override
	public Optional<Claim> findByClaimNumber(
			String claimNumber) {

		return claimRepository.findById(claimNumber);
	}

	@Override
	public List<Claim> findAll() {

		return claimRepository.findAll();
	}

	@Override
	public void deleteById(String claimNumber) {

		Claim claim = claimRepository.findById(claimNumber)
				.orElseThrow(() -> new NotFoundException(
						"Claim not found with claim number: "
						+ claimNumber
				));

		claimRepository.delete(claim);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ClaimResponseDTO> getAllClaims() {

		return claimRepository.findAllWithInsurance()
				.stream()
				.map(claimMapper::toResponseDTO)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ClaimResponseDTO getClaimByClaimNumber(String claimNumber) {

		Claim claim = claimRepository
				.findByClaimNumberWithInsurance(claimNumber)
				.orElseThrow(() -> new NotFoundException(
						"Claim not found with claim number: "
						+ claimNumber
				));

		return claimMapper.toResponseDTO(claim);
	}
}