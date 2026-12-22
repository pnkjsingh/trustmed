package com.trustMed.claimService.service;

import java.util.List;
import java.util.Optional;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.dto.ClaimResponseDTO;
import com.trustMed.claimService.dto.InsuranceClaimDTO;

public interface ClaimService {

	// Existing methods retained for compatibility
	List<Claim> findAll();

	Claim  save(Claim claim);

	Optional<Claim> findByClaimNumber(String claimNumber);

	void deleteById(String id);

	// New claim creation workflow
	Claim createClaim(InsuranceClaimDTO dto);

	// DTO-based claim retrieval methods

	List<ClaimResponseDTO> getAllClaims();

	ClaimResponseDTO getClaimByClaimNumber(String claimNumber);
}
