package com.trustMed.claimService.mapper;

import org.springframework.stereotype.Component;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.bean.Insurance;
import com.trustMed.claimService.dto.ClaimResponseDTO;

@Component
public class ClaimMapper {

	public ClaimResponseDTO toResponseDTO(Claim claim) {

		Insurance insurance = claim.getInsurance();

		return new ClaimResponseDTO(

				insurance.getInsuranceId(),

				insurance.getPolicyNumber(),

				claim.getClaimNumber(),

				insurance.getInsuranceType(),

				insurance.getInsuredName(),

				insurance.getInsuranceCompany(),

				insurance.getPremiumAmount(),

				claim.getClaimAmount(),

				claim.getClaimDate().toLocalDate(),

				insurance.getPolicyDate().toLocalDate(),

				claim.getAssignedTo()
		);
	}
}