package com.trustmed.DoctorQuestionnaireService.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "insured_questionnaire")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
	
public class InsuredQuestionnaire {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private int id;

	@Column(name = "claim_number")
	@NotBlank(message = "Claim Number must not be blank")
    private String claimNumber;

	@Column(name = "hospital_name")
	private String hospitalName;
	
	@Column(name = "chief_complained_at_time_of_admission")
	private String chiefComplained;
	@Column(name = "exact_duration_of_complaints")
	private String complaintsDuration;
	
	@Column(name = "diagnosis_as_per_doctor")
	private String diagnosisAsPerDoctor;
	@Column(name = "tests_undergone_before/during_hospitalization")
	private String testsBeforeOrDuringHospitalization;
	
	@Column(name = "date_time_of_admission")
	private String admissionDateTime;
	@Column(name = "date_time_of_discharge")
	private String dischargeDateTime;
	
	@Column(name = "room_rent_per_day")
	private Float roomRentPerDay;
	@Column(name = "type_of_room")
	private String roomType;
	
	@Column(name = "identity_proof")
	private String identityProof;
	@Column(name = "estimated_hospital_bill")
	private Float estimatedHospitalBill;

	@Column(name = "high_blood_pressure")
	private Boolean highBloodPressure;
	@Column(name = "hbp_drug_name")
	private String hbpTreatment;
	@Column(name = "hbp_duration")
	private String hbpSince;

	@Column(name = "diabetes_mellitus")
	private Boolean diabetesMellitus;
	@Column(name = "dm_drug_name")
	private String diabetesTreatment;
	@Column(name = "dm_duration")
	private String diabetesSince;

	@Column(name = "any_heart_disease")
	private Boolean heartDisease;
	@Column(name = "hd_drug_name")
	private String heartDiseaseTreatment;
	@Column(name = "hd_duration")
	private String heartDiseaseSince;

	@Column(name = "any_liver_disease")
	private Boolean anyLiverDisease;
	@Column(name = "liver_disease_drug_name")
	private String liverDiseaseDrugName;
	@Column(name = "liver_disease_duration")
	private String liverDiseaseSince;

	@Column(name = "any_kidney_disease")
	private Boolean kidneyDisease;
	@Column(name = "kidney_drug_name")
	private String kidneyDiseaseTreatment;
	@Column(name = "kd_duration")
	private String kidneyDiseaseSince;

	@Column(name = "neurological_disease")
	private Boolean neurologicalDisease;
	@Column(name = "neurological_disease_drug_name")
	private String neurologicalDiseaseTreatment;
	@Column(name = "neurological_disease_duration")
	private String neurologicalDiseaseSince;

	@Column(name = "cancer")
	private Boolean cancer;
	@Column(name = "cancer_drug_name")
	private String cancerTreatment;
	@Column(name = "cancer_duration")
	private String cancerSince;

	@Column(name = "respiratory_illness")
	private Boolean respiratoryIllness;
	@Column(name = "respiratory_illness_drug_name")
	private String respiratoryIllnessTreatment;
	@Column(name = "respiratory_illness_duration")
	private String respiratoryIllnessSince;

	@Column(name = "arthritis")
	private Boolean arthritis;
	@Column(name = "arthritis_drug_name")
	private String arthritisTreatment;
	@Column(name = "arthritis_duration")
	private String arthritisSince;

	@Column(name = "any_major_disease")
	private Boolean anyMajorDisease;
	@Column(name = "disease_drug_name")
	private String otherDiseaseTreatment;
	@Column(name = "disease_duration")
	private String diseaseSince;

	@Column(name = "job_details")
	private String jobDetails;
	@Column(name = "alcohol_smoking_tobacco")
	private String alcoholSmokingTobacco;
	@Column(name = "description")
	private String description;

	@Column(name = "questionnaire_date")
	private String questionnaireDate;

}