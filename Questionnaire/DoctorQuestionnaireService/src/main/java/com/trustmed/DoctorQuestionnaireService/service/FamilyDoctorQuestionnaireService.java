package com.trustmed.DoctorQuestionnaireService.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.trustmed.DoctorQuestionnaireService.model.FamilyDoctorQuestionnaire;

public interface FamilyDoctorQuestionnaireService {
	
	public FamilyDoctorQuestionnaire createFamilyDoctorRecord(FamilyDoctorQuestionnaire familyDoctor);
	
//	public Optional<FamilyDoctorQuestionnaire> getFamilyDoctorRecordById(int id);
	public FamilyDoctorQuestionnaire getFamilyDoctorRecordById(int id);
	public FamilyDoctorQuestionnaire getFamilyDoctorRecordByClaimNumber(String claimNumber);
	
//	public Optional<FamilyDoctorQuestionnaire> updateFamilyDoctorRecord(int id, FamilyDoctorQuestionnaire familyDoctor);
	public FamilyDoctorQuestionnaire updateFamilyDoctorRecord(int id, FamilyDoctorQuestionnaire familyDoctor);

//	public List<FamilyDoctorQuestionnaire> getAllFamilyDoctorRecord();

	long countAllFamilyRecord();

	Page<FamilyDoctorQuestionnaire> getAllFamilyDoctors(Pageable pageable);

}
