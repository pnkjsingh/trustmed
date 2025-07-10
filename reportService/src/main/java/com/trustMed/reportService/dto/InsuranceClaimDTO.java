package com.trustMed.reportService.dto;

import java.sql.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InsuranceClaimDTO {

	private String claimNumber;
    private double claimAmount;
    private String claimType;
    private Date claimDate;
    private String assignedTo;

    private int insuranceId;
    private String policyNumber;
    private String insuredName;
    private String idName;
    private String idNumber;
    private String insuranceCompany;
    private double premiumAmount;
    private Date policyDate;

}