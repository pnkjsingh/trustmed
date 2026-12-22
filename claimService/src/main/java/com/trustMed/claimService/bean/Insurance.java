package com.trustMed.claimService.bean;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
	name = "Insurance",
	uniqueConstraints = {
		@UniqueConstraint(
			name="uk_insurance_company_policy",
			columnNames= {
				"insurance_company",
				"policy_number"
				}
			)
		}
	)
@Getter
@Setter
@NoArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class Insurance {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "insurance_id")
	@ToString.Include
    private int insuranceId;

	@NotBlank(message = "Policy number is required")
	@Column(name = "policy_number", nullable = false)
	private String policyNumber;

	@Column(name = "insurance_type")
	private String insuranceType;

	@NotBlank(message = "Insured name is required")
	@Column(name = "insured_name", nullable = false)
	private String insuredName;

	@NotBlank(message ="insurance company is required")
	@Column(name = "insurance_company", nullable = false)
	private String insuranceCompany;

	@Positive(message = "Premium amount must be greater than zero")
	@Column(name = "premium_amount", nullable = false)
	private double premiumAmount;

	@NotNull(message ="Policy date is required")
	@Column(name="policy-date", nullable = false)
	private Date policyDate;

	 // One insurance policy can have multiple claims.
    @OneToMany(
        mappedBy = "insurance",
        fetch = FetchType.LAZY
    )

    private List<Claim> claims=new ArrayList<>();

    //	Constructor without generated insurance ID
	public Insurance(String policyNumber, String insuranceType, String insuredName, String insuranceCompany,
			double premiumAmount, Date policyDate) {
		this.policyNumber = policyNumber;
		this.insuranceType = insuranceType;
		this.insuredName = insuredName;
		this.insuranceCompany = insuranceCompany;
		this.premiumAmount = premiumAmount;
		this.policyDate = policyDate;
	}

//	Full parameterized Constructor
	public Insurance(int insuranceId, String policyNumber, String insuranceType, String insuredName,
			String insuranceCompany, double premiumAmount, Date policyDate, List<Claim> claims) {
		this(
			policyNumber,
			insuranceType,
			insuredName,
			insuranceCompany,
			premiumAmount,
			policyDate
			);
		this.insuranceId=insuranceId;
		this.claims=claims !=null
				? new ArrayList<>(claims)
				: new ArrayList<>();
	}
}