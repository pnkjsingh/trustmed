package com.trustMed.claimService.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ClaimResponseDTO {

	private final Integer insuranceId;

	private final String policyNumber;

	private final String claimNumber;

	private final String insuranceType;

	private final String insuredName;

	private final String insuranceCompany;

	private final double premiumAmount;

	private final double claimAmount;

	@JsonFormat(pattern = "yyyy-MM-dd")
	private final LocalDate claimDate;

	@JsonFormat(pattern = "yyyy-MM-dd")
	private final LocalDate policyDate;

	private final String assignedTo;
}