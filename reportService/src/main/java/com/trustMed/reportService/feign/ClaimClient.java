package com.trustMed.reportService.feign;

import java.util.Date;
import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.trustMed.reportService.dto.InsuranceClaimDTO;

//@FeignClient(name = "claimService", url = "http://localhost:8010") // use service name if using Eureka
@FeignClient(name = "claimService" )  // adjust if behind gateway
public interface ClaimClient {

	@GetMapping("/api/claims/all")
	List<InsuranceClaimDTO> getAllClaims();
//	@GetMapping("/api/claims/getAll")
//	public ResponseEntity<?> getAllClaims();
	
	@GetMapping("/api/claims/get/{claimNumber}")
	public InsuranceClaimDTO getClaimByClaimNumber(String claimNumber);
	
	@GetMapping("/api/claims/by-insurance")
    List<InsuranceClaimDTO> getClaimsByInsuranceCompany(@RequestParam("company") String company);

    @GetMapping("/api/claims/by-date-range")
    List<InsuranceClaimDTO> getClaimsByDateRange(@RequestParam("startDate") Date startDate, @RequestParam("endDate") Date endDate);

    @GetMapping("/api/claims/above-amount")
    List<InsuranceClaimDTO> getClaimsAboveAmount(@RequestParam("amount") double amount);

    @GetMapping("/api/claims/by-type")
    List<InsuranceClaimDTO> getClaimsByType(@RequestParam("type") String type);

    @GetMapping("/api/claims/by-assigned-person")
    List<InsuranceClaimDTO> getClaimsByAssignedPerson(@RequestParam("assignedTo") String assignedTo);

    @GetMapping("/api/claims/by-policy-number")
    List<InsuranceClaimDTO> getClaimsByPolicyNumber(@RequestParam("policyNumber") String policyNumber);
}

