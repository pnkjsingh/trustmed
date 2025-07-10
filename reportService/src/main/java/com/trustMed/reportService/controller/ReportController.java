package com.trustMed.reportService.controller;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trustMed.reportService.ReportService;
import com.trustMed.reportService.dto.InsuranceClaimDTO;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/reports")
public class ReportController {

	private static final Logger logger = LoggerFactory.getLogger(ReportController.class);
	
	@Autowired
	private ReportService reportService;

	@GetMapping("/claims")
	public ResponseEntity<?> getAllClaimReports() {
		logger.info("Received request to fetch all claims report \n");
		List<InsuranceClaimDTO> claims = reportService.fetchAllClaims();
		if (claims.isEmpty()) {
			logger.info("claims report is Empty");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No claims found");
		}
		logger.info("Returning all claims report ");
		return ResponseEntity.ok(claims);
	}

	@GetMapping("/claims/by-insurance")
	public List<InsuranceClaimDTO> getClaimsByInsuranceCompany(@RequestParam String company) {
		return reportService.getClaimsByInsuranceCompany(company);
	}
	
	@GetMapping("/claims/by-date-range")
	public List<InsuranceClaimDTO> getClaimsByDateRange(@RequestParam Date startDate, @RequestParam Date endDate) {
		return reportService.getClaimsByDateRange(startDate, endDate);
	}
	
	@GetMapping("/claims/above-amount")
	public List<InsuranceClaimDTO> getClaimsAboveAmount(@RequestParam double amount) {
	    return reportService.getClaimsAboveAmount(amount);
	}
	
	@GetMapping("/claims/by-type")
	public List<InsuranceClaimDTO> getClaimsByType(@RequestParam String type) {
	    return reportService.getClaimsByType(type);
	}
	
	@GetMapping("/claims/by-assigned-person")
	public List<InsuranceClaimDTO> getClaimsByAssignedPerson(@RequestParam String assignedTo) {
	    return reportService.getClaimsByAssignedPerson(assignedTo);
	}
	
	@GetMapping("/claims/by-policy-number")
	public List<InsuranceClaimDTO> getClaimsByPolicyNumber(@RequestParam String policyNumber) {
	    return reportService.getClaimsByPolicyNumber(policyNumber);
	}

}
