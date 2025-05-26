package com.trustmed.DoctorQuestionnaireService.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.trustmed.DoctorQuestionnaireService.model.TreatingDoctor;

public interface TreatingDoctorService {

	public TreatingDoctor createTreatingDoctorRecord(TreatingDoctor treatingDoctor);

//	public Optional<TreatingDoctor> getTreatingDoctorRecordById(int id);
	public TreatingDoctor getTreatingDoctorRecordById(int id);

	public TreatingDoctor getTreatingDoctorRecordByClaimNumber(String claimNumber);

//	public Optional<TreatingDoctor> UpdateTreatingDoctorRecord(int id, TreatingDoctor doctor);
	public TreatingDoctor UpdateTreatingDoctorRecord(int id, TreatingDoctor doctor);

//	public List<TreatingDoctor> getAllTreatingDoctorRecords();
	
	public long countAllTreatingRecord();
	
	public Page<TreatingDoctor> getAllTreatingDoctors(Pageable pageable);
}
