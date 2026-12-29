package com.trustMed.familyDoctorQuestionnaire.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.familyDoctorQuestionnaire.dto.FamilyDoctorCreationResult;
import com.trustMed.familyDoctorQuestionnaire.entity.FamilyDoctorQuestionnaire;
import com.trustMed.familyDoctorQuestionnaire.exception.BadRequestException;
import com.trustMed.familyDoctorQuestionnaire.repository.FamilyDoctorRepository;
import com.trustMed.familyDoctorQuestionnaire.service.FamilyDoctorServices;
import com.trustMed.familyDoctorQuestionnaire.util.MySqlExceptionUtils;

@Service
public class FamilyDoctorServicesImpl implements FamilyDoctorServices {

	private FamilyDoctorRepository familyDoctorRepository;

	@Autowired
	public FamilyDoctorServicesImpl(FamilyDoctorRepository theFamilyDoctorRepository) {
		familyDoctorRepository=theFamilyDoctorRepository;
	}

	@Override
	@Transactional(propagation = Propagation.NEVER)
	public FamilyDoctorCreationResult createFDoctorQuestionnaire(FamilyDoctorQuestionnaire doctorQuestionnaiore) {

		//1. Validate claim number
		if(doctorQuestionnaiore==null||
				doctorQuestionnaiore.getClaimNumber()==null||
				doctorQuestionnaiore.getClaimNumber().trim().isBlank()) {

			throw new BadRequestException("Claim number is required");
		}

		//2. Reject client-generated ID
		if(doctorQuestionnaiore.getId()!=null) {
			throw new BadRequestException("ID must not be provided during creation");
		}

		//3.Normalize claim number
		String claimNumber = doctorQuestionnaiore.getClaimNumber().trim();
		if(claimNumber.length()>255) {
			throw new BadRequestException("Claim number is too long");
		}
		doctorQuestionnaiore.setClaimNumber(claimNumber);

		//4. Sequential idempotency
		Optional<FamilyDoctorQuestionnaire> exiting =
				familyDoctorRepository.findByClaimNumber(claimNumber);
		if(exiting.isPresent()) {
			return new FamilyDoctorCreationResult(exiting.get(),
					false
			);
		}

		try {
			//5. Insert new Questionnaire
			FamilyDoctorQuestionnaire saved =
					familyDoctorRepository.saveAndFlush(doctorQuestionnaiore);

			return new FamilyDoctorCreationResult(saved, true);
		}catch(DataIntegrityViolationException exception) {

			//6. Concurrent duplicate protection
			if(MySqlExceptionUtils.isDuplicateKey(exception)) {

				Optional<FamilyDoctorQuestionnaire> concurrentRecord =
						familyDoctorRepository.findByClaimNumber(claimNumber);

				if(concurrentRecord.isPresent()) {
					return new FamilyDoctorCreationResult(concurrentRecord.get(),false);
				}
			}

			throw exception;
		}
	}

	@Override
	public Optional<FamilyDoctorQuestionnaire> getRecordById(int id) {
		if(id<0) {
			throw new BadRequestException("Check id");
		}

		Optional<FamilyDoctorQuestionnaire> result= familyDoctorRepository.findById(id);

		if(result.isEmpty()) {
			throw new RuntimeException("No Record available for given doctor_Questionnaire Id: "+id);
		}
		return result;
	}

	@Override
	public Optional<FamilyDoctorQuestionnaire> updateFDoctorRecord(int id,	FamilyDoctorQuestionnaire doctorQuestionnaire) {

		Optional<FamilyDoctorQuestionnaire> result=	familyDoctorRepository.findById(id);
		if(result.isPresent()) {
			return result.map(familyDoctor->{
				familyDoctor.setDiabetesMellitus(doctorQuestionnaire.getDiabetesMellitus());
				familyDoctor.setDiabetesRx(doctorQuestionnaire.getDiabetesRx());
				familyDoctor.setDiabetesSince(doctorQuestionnaire.getDiabetesSince());
				familyDoctor.setDoctorName(doctorQuestionnaire.getDoctorName());
				familyDoctor.setHighBloodPressure(doctorQuestionnaire.getHighBloodPressure());
				familyDoctor.setHbpRx(doctorQuestionnaire.getHbpRx());
				familyDoctor.setHbpSince(doctorQuestionnaire.getHbpSince());
				familyDoctor.setHeartDisease(doctorQuestionnaire.getHeartDisease());
				familyDoctor.setQueDate(doctorQuestionnaire.getQueDate());
				familyDoctor.setRespiratoryIllness(doctorQuestionnaire.getRespiratoryIllness());
				familyDoctor.setRiRx(doctorQuestionnaire.getRiRx());
				familyDoctor.setRiSince(doctorQuestionnaire.getRiSince());
				familyDoctor.setHeartDiseaseSince(doctorQuestionnaire.getHeartDiseaseSince());
				familyDoctor.setHeartDiseaseRx(doctorQuestionnaire.getHeartDiseaseRx());
				return familyDoctorRepository.save(familyDoctor);
			});
		}
		return familyDoctorRepository.findById(id);
	}

	@Override
	public List<FamilyDoctorQuestionnaire> getAllRecords() {
		return familyDoctorRepository.findAll();
	}

	@Override
	public void deleteById(int id) {
		// TODO Auto-generated method stub
		Optional<FamilyDoctorQuestionnaire> result=familyDoctorRepository.findById(id);
		if(result.isPresent()) {
			familyDoctorRepository.deleteById(id);
		}
		else {
			//Not found doctor Questionnaire detail of given doctor number
			throw new RuntimeException("did not found Family doctor Questionnaire id"+id);

		}
	}

}