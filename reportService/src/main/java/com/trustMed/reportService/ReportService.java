package com.trustMed.reportService;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trustMed.reportService.dto.InsuranceClaimDTO;
import com.trustMed.reportService.feign.ClaimClient;

@Service
public class ReportService {
	
	@Autowired
	private ClaimClient claimServiceClient;

	public List<InsuranceClaimDTO> fetchAllClaims() {
		return claimServiceClient.getAllClaims();
	}
	
	public List<InsuranceClaimDTO> getClaimsByInsuranceCompany(String company) {
        return claimServiceClient.getClaimsByInsuranceCompany(company);
    }

    public List<InsuranceClaimDTO> getClaimsByDateRange(Date startDate, Date endDate) {
        return claimServiceClient.getClaimsByDateRange(startDate, endDate);
    }

    public List<InsuranceClaimDTO> getClaimsAboveAmount(double amount) {
        return claimServiceClient.getClaimsAboveAmount(amount);
    }

    public List<InsuranceClaimDTO> getClaimsByType(String type) {
        return claimServiceClient.getClaimsByType(type);
    }

    public List<InsuranceClaimDTO> getClaimsByAssignedPerson(String name) {
        return claimServiceClient.getClaimsByAssignedPerson(name);
    }

    public List<InsuranceClaimDTO> getClaimsByPolicyNumber(String policyNumber) {
        return claimServiceClient.getClaimsByPolicyNumber(policyNumber);
    }
}
