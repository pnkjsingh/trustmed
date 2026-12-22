package com.trustMed.claimService.service;

import java.util.List;

import com.trustMed.claimService.bean.Insurance;
import com.trustMed.claimService.dto.InsuranceClaimDTO;

public interface InsuranceService {

	List<Insurance> getAllInsurance();

	Insurance createInsurance(Insurance insurance);

	public void deleteById(int id);

	// Find existing insurance or create a new policy
	Insurance findOrCreateInsurance(InsuranceClaimDTO dto);
}
