package com.trustMed.claimService.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.dto.ApiResponse;
import com.trustMed.claimService.dto.ClaimResponseDTO;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.service.ClaimService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

	private final ClaimService claimService;

	// Constructor injection
	public ClaimController(ClaimService claimService) {
		this.claimService = claimService;
	}

	// ==========================================
	// 1. Create insurance claim
	// ==========================================

	@PostMapping("/create")
	public ResponseEntity<ApiResponse<Map<String, String>>>
			addInsuranceClaim(
					@Valid @RequestBody InsuranceClaimDTO insuranceClaimDTO) {

		// Delegate business logic to service layer
		Claim savedClaim =
				claimService.createClaim(insuranceClaimDTO);

		// Prepare response data
		Map<String, String> responseData = Map.of(
				"claimNumber",
				savedClaim.getClaimNumber()
		);

		// Prepare standardized success response
		ApiResponse<Map<String, String>> response =
				new ApiResponse<>(
						HttpStatus.CREATED.value(),
						"Insurance Claim added successfully!",
						responseData
				);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
	}

	// ==========================================
	// 2. Fetch all claims
	// ==========================================

	@GetMapping("/getall")
	public ResponseEntity<ApiResponse<List<ClaimResponseDTO>>> getAllClaims() {

		List<ClaimResponseDTO> claims =	claimService.getAllClaims();

		ApiResponse<List<ClaimResponseDTO>> response =
				new ApiResponse<>(

						HttpStatus.OK.value(),

						"Claims fetched successfully!",

						claims
			);

		return ResponseEntity.ok(response);
	}

	// ==========================================
	// 3. Fetch claim by claim number
	// ==========================================

	@GetMapping("/get/{claimNumber}")
	public ResponseEntity<ApiResponse<ClaimResponseDTO>>
			getByClaimNumber(
	                @PathVariable String claimNumber) {

		ClaimResponseDTO claim =
				claimService.getClaimByClaimNumber(claimNumber);

		ApiResponse<ClaimResponseDTO> response =
				new ApiResponse<>(

						HttpStatus.OK.value(),

						"Claim fetched successfully!",

						claim
			);

		return ResponseEntity.ok(response);
	}

	// ==========================================
	// 4. Delete claim by claim number
	// ==========================================

//	@DeleteMapping("/delete/{claimNumber}")
//	public ResponseEntity<String> deleteByClaimNumber(
//			@PathVariable String claimNumber) {
//
//		claimService.deleteById(claimNumber);
//
//		return ResponseEntity.ok(
//				"Claim Details with claim number \""
//				+ claimNumber
//				+ "\" deleted successfully."
//		);
//	}

	@DeleteMapping("/delete/{claimNumber}")
	public ResponseEntity<String> deleteByClaimNumber(
	        @PathVariable String claimNumber) {

	    return ResponseEntity
	            .status(HttpStatus.SERVICE_UNAVAILABLE)
	            .body("Claim deletion is temporarily disabled.");
	}
}