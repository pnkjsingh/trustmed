package com.trustMed.familyDoctorQuestionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
	name="family_doctor",
	uniqueConstraints = {
		@UniqueConstraint(
			name="uk_family_doctor_claim_number",
			columnNames="claim_number"
		)
	}
)
public class FamilyDoctorQuestionnaire {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="Id")
	private Integer id;

	@Column(
		name = "claim_number",
		nullable = false,
		updatable = false
	)
    private String claimNumber;

	@Column(name="High_Blood_pressure")
	Boolean highBloodPressure;
	@Column(name="HBP_Since")
	String hbpSince;
	@Column(name="HBP_Rx")
	String hbpRx;

	@Column(name="Diabetes Mellitus")
	Boolean diabetesMellitus;
	@Column(name="DM_Since")
	String diabetesSince;
	@Column(name="DM_Rx")
	String diabetesRx;

	@Column(name="Any_Respiratory_illness")
	Boolean respiratoryIllness;
	@Column(name="RI_Since")
	String riSince;
	@Column(name="Ri_Rx")
	String riRx;

	@Column(name="chronic heart disease/thyroid illness")
	Boolean heartDisease;
	@Column(name="chronic_heart_disease_since")
	String heartDiseaseSince;
	@Column(name="chronic_heart_disease_rx")
	String heartDiseaseRx;

	@Column(name="Questionnaire_Date")
	String queDate;

	@Column(name="Doctor_Name")
	String doctorName;

}