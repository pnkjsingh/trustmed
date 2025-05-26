package com.trustmed.DoctorQuestionnaireService.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.trustmed.DoctorQuestionnaireService.model.InsuredQuestionnaire;

public interface InsuredQuestionnaireService {

	public InsuredQuestionnaire createInsuredQuestionnaire(InsuredQuestionnaire insuredQuestionnaire);

//	public Optional<InsuredQuestionnaire> getInsuredById(int id);
	public InsuredQuestionnaire getInsuredById(int id);

//	public List<InsuredQuestionnaire> getAllInsuredRecords();

//	public Optional<InsuredQuestionnaire> updateInsuredRecord(int id, InsuredQuestionnaire insuredQuestionnaire);
	public InsuredQuestionnaire updateInsuredRecord(int id, InsuredQuestionnaire insuredQuestionnaire);
	
	long countAllInsuredRecord();

	Page<InsuredQuestionnaire> getAllInsuredRecords(Pageable pageable);

	public InsuredQuestionnaire getInsuredRecordByClaimNumber(String claimNumber);

}
