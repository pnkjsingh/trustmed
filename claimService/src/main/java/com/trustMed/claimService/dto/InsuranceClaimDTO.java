package com.trustMed.claimService.dto;

import java.sql.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InsuranceClaimDTO {

	@NotBlank(message="Policy number is required")
	private String policyNumber;

	@NotBlank(message="claim number is required")
	private String claimNumber;

	@NotBlank(message="Insurance type is required")
	private String insuranceType;

	@NotBlank(message="Insured name is required")
	private String insuredName;

	@NotBlank(message="Insurance company is required")
	private String insuranceCompany;

	@NotNull(message="premium amount is required")
	@Positive(message="Premium amount must be greater than zero")
	private Double premiumAmount;

	@NotNull(message="claim amount is required")
	@Positive(message="claim amount must be greater than zero")
	private Double claimAmount;

	@NotNull(message="claim date is required")
	private Date claimDate;

	@NotNull(message="policy date is required")
	private Date policyDate;

	private String assignedTo;

	@JsonIgnore
	@AssertTrue(message = "Please enter a valid Policy number ")
	public boolean isPolicyNumberValid() {

		if (policyNumber == null || policyNumber.isBlank()) {
			return true;
		}

		String value=policyNumber.trim();

		return (!value.equalsIgnoreCase("null")
				&&!value.equalsIgnoreCase("false")
				&&!value.equalsIgnoreCase("undefined"));
	}

	@JsonIgnore
	@AssertTrue(message = "Please enter a valid claim number")
	public boolean isClaimNumberValid() {

		if (claimNumber == null || claimNumber.isBlank()) {
			return true;
		}

		String value=claimNumber.trim();

		return (!value.equalsIgnoreCase("null")
				&&!value.equalsIgnoreCase("false")
				&&!value.equalsIgnoreCase("undefined"));
	}

	@JsonIgnore
	@AssertTrue(message = "Claim date cannot be before policy date")
	public boolean isClaimDateValid() {

		if (claimDate == null || policyDate == null) {
			return true;
		}

		return !claimDate.before(policyDate);
	}

	@JsonIgnore
	@AssertTrue(message = "please select a valid insurance type")
	public boolean isInsuranceTypeValid() {
		if(insuranceType==null || insuranceType.isBlank()) {
			return true;
		}
		return !"false".equalsIgnoreCase(insuranceType.trim());
	}

}