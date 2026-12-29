package com.trustMed.claimService.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.bean.Insurance;
import com.trustMed.claimService.bean.QuestionnaireOutbox;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.enums.QuestionnaireType;
import com.trustMed.claimService.exception.DuplicateClaimException;
import com.trustMed.claimService.repository.ClaimInsertRepository;
import com.trustMed.claimService.repository.ClaimRepository;
import com.trustMed.claimService.repository.QuestionnaireOutboxRepository;
import com.trustMed.claimService.service.InsuranceService;
import com.trustMed.claimService.util.MySqlExceptionUtils;

@Service
public class ClaimCreationService {

	private final ClaimRepository claimRepository;

	private final InsuranceService insuranceService;

	private final ClaimInsertRepository claimInsertRepository;

	private final QuestionnaireOutboxRepository questionnaireOutboxRepository;

	public ClaimCreationService(
			ClaimRepository claimRepository,
			InsuranceService insuranceService,
			ClaimInsertRepository claimInsertRepository,
			QuestionnaireOutboxRepository questionnaireOutboxRepository) {

		this.claimRepository = claimRepository;
		this.insuranceService = insuranceService;
		this.claimInsertRepository = claimInsertRepository;
		this.questionnaireOutboxRepository = questionnaireOutboxRepository;
	}

	@Transactional
	public Claim createClaim(InsuranceClaimDTO dto) {

		String claimNumber = dto.getClaimNumber().trim();

		// Early duplicate claim number validation
		if (claimRepository.existsById(claimNumber)) {

			throw new DuplicateClaimException(
					"Claim already exists with claim number: "
					+ claimNumber
			);
		}

		// Find or create insurance
		Insurance insurance =
				insuranceService.findOrCreateInsurance(dto);

		// Prepare claim
		Claim claim = new Claim();

		claim.setClaimNumber(claimNumber);
		claim.setClaimAmount(dto.getClaimAmount());
		claim.setClaimDate(dto.getClaimDate());
		claim.setAssignedTo(dto.getAssignedTo());
		claim.setInsurance(insurance);
		Claim savedClaim;

		try {

//			// Save claim inside the same transaction
//			return claimRepository.saveAndFlush(claim);
//			// Insert-only operation
//			return claimInsertRepository.insert(claim);
			// Insert-only operation
			savedClaim = claimInsertRepository.insert(claim);
		}catch(DataIntegrityViolationException exception) {

			// Database-level duplicate protection
			if (MySqlExceptionUtils.isDuplicateKey(exception)) {

				throw new DuplicateClaimException(
						"Claim already exists with claim number: "
						+ claimNumber
				);
			}
			throw exception;
		}
		// Create outbox events within the same transaction
		createOutboxEvents(savedClaim.getClaimNumber());
		return savedClaim;
	}

	private void createOutboxEvents(String claimNumber) {

		List<QuestionnaireOutbox> events = List.of(
			new QuestionnaireOutbox(claimNumber, QuestionnaireType.INSURED),
			new QuestionnaireOutbox(claimNumber, QuestionnaireType.FAMILY_DOCTOR),
			new QuestionnaireOutbox(claimNumber, QuestionnaireType.TREATING_DOCTOR)
		);

		questionnaireOutboxRepository.saveAll(events);
	}
}