package com.trustMed.claimService.bean;

import java.sql.Date;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "Claim")
@Setter
@Getter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Claim {

	@NotBlank(message = "Claim Number is required")
	@Id
    @Column(name = "claim_number", nullable=false)
	@ToString.Include
    private String claimNumber;

	@Positive(message="Claim amount must be greater than zero")
	@Column(name = "claim_amount", nullable=false)
    private double claimAmount;

	@NotNull(message = "Claim date is required")
	@Column(name = "claim_date", nullable=false)
    private Date claimDate;

	@Column(name = "assigned_to")
    private String assignedTo;

	@Column(name = "deleted", nullable = false)
	private boolean deleted = false;

	@Column(name = "deleted_at")
	private Instant deletedAt;

	@Column(name = "deleted_by", length = 255)
	private String deletedBy;

//	Many claims can belong to one insurance policy.
//	Commented on 17/12/26
	@NotNull(message = "Insurance is required")
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "insurance_id",
            nullable = false
    )
    @JsonBackReference
    private Insurance insurance;

//	Parameterized constructor
	public Claim(String claimNumber, double claimAmount,
			Date claimDate, String assignedTo,
			Insurance insurance) {
//		super();
		this.claimNumber = claimNumber;
		this.claimAmount = claimAmount;
		this.claimDate = claimDate;
		this.assignedTo = assignedTo;
		this.insurance = insurance;
	}
}