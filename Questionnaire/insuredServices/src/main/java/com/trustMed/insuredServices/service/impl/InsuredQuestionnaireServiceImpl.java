package com.trustMed.insuredServices.service.impl;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.insuredServices.dto.QuestionnaireCreationResult;
import com.trustMed.insuredServices.entity.InsuredQuestionnaire;
import com.trustMed.insuredServices.exception.BadRequestException;
import com.trustMed.insuredServices.exception.NotFoundException;
import com.trustMed.insuredServices.repository.InsuredQuestionnaireRepository;
import com.trustMed.insuredServices.service.InsuredQuestionnaireService;

@Service
public class InsuredQuestionnaireServiceImpl implements InsuredQuestionnaireService {

	private InsuredQuestionnaireRepository insuredQuestionnaireRepository;

	@Autowired
	public InsuredQuestionnaireServiceImpl(InsuredQuestionnaireRepository theInsuredQuestionnaireRepository) {
		insuredQuestionnaireRepository = theInsuredQuestionnaireRepository;
	}

	@Override
	@Transactional(propagation = Propagation.NEVER)
	public QuestionnaireCreationResult createInsuredQuestionnaire(
			InsuredQuestionnaire insuredQuestionnaire) {

		// 1. Validate input
		if (insuredQuestionnaire == null
				|| insuredQuestionnaire.getClaimNumber() == null
				|| insuredQuestionnaire.getClaimNumber().isBlank()) {

			throw new BadRequestException(
					"Claim number is required");
		}

		// 2. Prevent unintended updates
		if (insuredQuestionnaire.getId() != 0) {

			throw new BadRequestException(
					"ID must not be provided during creation");
		}

		// 3. Normalize claim number
		String claimNumber =
				insuredQuestionnaire.getClaimNumber().trim();

		insuredQuestionnaire.setClaimNumber(claimNumber);

		// 4. Check whether questionnaire already exists
		Optional<InsuredQuestionnaire> existingRecord =
				insuredQuestionnaireRepository
					.findByClaimNumber(claimNumber);

		if (existingRecord.isPresent()) {

			return new QuestionnaireCreationResult(
					existingRecord.get(), false);
		}

		// 5. Create new questionnaire
		try {
			InsuredQuestionnaire savedQuestionnaire =
					insuredQuestionnaireRepository
						.saveAndFlush(insuredQuestionnaire);
			return new QuestionnaireCreationResult(
					savedQuestionnaire, true);

		} catch (DataIntegrityViolationException exception) {

			// 6. Handle concurrent duplicate creation
			if (isDuplicateKey(exception)) {

				return insuredQuestionnaireRepository
						.findByClaimNumber(claimNumber)
						.map(record ->
						new QuestionnaireCreationResult(
								record, false))
						.orElseThrow(() -> exception);
			}

			throw exception;
		}
	}

	@Override
	public Optional<InsuredQuestionnaire> updateInsuredRecord(int id,
			InsuredQuestionnaire insuredQuestionnaire) {

		Optional<InsuredQuestionnaire> result=insuredQuestionnaireRepository.findById(id);
		if(result.isPresent()) {
			return result.map(insured->{

				insured.setAdmissionDateTime(insuredQuestionnaire.getAdmissionDateTime());
				insured.setAlcoholSmokingTobacco(insuredQuestionnaire.getAlcoholSmokingTobacco());

				insured.setAnyHeartDisease(insuredQuestionnaire.getAnyHeartDisease());
				insured.setHeartDiseaseDuration(insuredQuestionnaire.getHeartDiseaseDuration());
				insured.setHeartDiseaseDrugName(insuredQuestionnaire.getHeartDiseaseDrugName());

				insured.setAnyLiverDisease(insuredQuestionnaire.getAnyLiverDisease());
				insured.setLiverDiseaseDuration(insuredQuestionnaire.getLiverDiseaseDuration());
				insured.setLiverDiseaseDrugName(insuredQuestionnaire.getLiverDiseaseDrugName());

				insured.setAnyMajorDisease(insuredQuestionnaire.getAnyMajorDisease());
				insured.setDiseaseDuration(insuredQuestionnaire.getDiseaseDuration());
				insured.setDiseaseDrugName(insuredQuestionnaire.getDiseaseDrugName());

				insured.setArthritis(insuredQuestionnaire.getArthritis());
				insured.setArthritisDuration(insuredQuestionnaire.getArthritisDuration());
				insured.setArthritisDrugName(insuredQuestionnaire.getArthritisDrugName());

				insured.setCancer(insuredQuestionnaire.getCancer());
				insured.setCancerDuration(insuredQuestionnaire.getCancerDuration());
				insured.setCancerDrugName(insuredQuestionnaire.getCancerDrugName());

				insured.setChiefComplained(insuredQuestionnaire.getChiefComplained());
				insured.setComplaintsDuration(insuredQuestionnaire.getComplaintsDuration());
				insured.setDescription(insuredQuestionnaire.getDescription());
				insured.setDiabetesMellitus(insuredQuestionnaire.getDiabetesMellitus());
				insured.setDiabetesMellitusDuration(insuredQuestionnaire.getDiabetesMellitusDuration());
				insured.setDiabetesMellitusDrugName(insuredQuestionnaire.getDiabetesMellitusDrugName());
				insured.setDiagnosisAsPerDoctor(insuredQuestionnaire.getDiagnosisAsPerDoctor());

				insured.setDischargeDateTime(insuredQuestionnaire.getDischargeDateTime());
				insured.setEstimatedHospitalBill(insuredQuestionnaire.getEstimatedHospitalBill());

				insured.setHighBloodPressure(insuredQuestionnaire.getHighBloodPressure());
				insured.setHbpDuration(insuredQuestionnaire.getHbpDuration());
				insured.setHbpDrugName(insuredQuestionnaire.getHbpDrugName());

				insured.setHospitalName(insuredQuestionnaire.getHospitalName());
				insured.setIdentityProof(insuredQuestionnaire.getIdentityProof());
				insured.setJobDetails(insuredQuestionnaire.getJobDetails());

				insured.setKidneyDisease(insuredQuestionnaire.getKidneyDisease());
				insured.setKidneyDiseaseDuration(insuredQuestionnaire.getKidneyDiseaseDuration());
				insured.setKidneyDrugName(insuredQuestionnaire.getKidneyDrugName());

				insured.setNeurologicalDisease(insuredQuestionnaire.getNeurologicalDisease());
				insured.setNeurologicalDiseaseDuration(insuredQuestionnaire.getNeurologicalDiseaseDuration());
				insured.setNeurologicalDiseaseDrugName(insuredQuestionnaire.getNeurologicalDiseaseDrugName());

				insured.setRespiratoryIllness(insuredQuestionnaire.getRespiratoryIllness());
				insured.setRespiratoryIllnessDuration(insuredQuestionnaire.getRespiratoryIllnessDuration());
				insured.setRespiratoryIllnessDrugName(insuredQuestionnaire.getRespiratoryIllnessDrugName());

				insured.setQuestionnaireDate(insuredQuestionnaire.getQuestionnaireDate());
				insured.setRoomRentPerDay(insuredQuestionnaire.getRoomRentPerDay());
				insured.setRoomType(insuredQuestionnaire.getRoomType());
				insured.setTestsBeforeOrDuringHospitalization(insuredQuestionnaire.getTestsBeforeOrDuringHospitalization());

				return insuredQuestionnaireRepository.save(insured);
			});
		}
		return insuredQuestionnaireRepository.findById(id);
	}

	@Override
	public Optional<InsuredQuestionnaire> getInsuredById(int id) {
		if(id<0) {
			throw new BadRequestException("Check id");
		}

		Optional<InsuredQuestionnaire> result= insuredQuestionnaireRepository.findById(id);

		if(result.isEmpty()) {
			throw new NotFoundException("No Record available for Id: "+id);
		}
		return result;
	}

	@Override
	public List<InsuredQuestionnaire> getAllInsuredRecords() {
		List<InsuredQuestionnaire> result= insuredQuestionnaireRepository.findAll();
		if(result.isEmpty()) {
			throw new NotFoundException("No record found for Insured Questionnaire");
		}

		return result;
	}

	@Override
	public void deleteById(int id) {
		Optional<InsuredQuestionnaire> result=insuredQuestionnaireRepository.findById(id);
		if(result.isPresent()) {
			insuredQuestionnaireRepository.deleteById(id);
		}else {
			throw new RuntimeException("Did not found InsuredQuestionnaire id"+id);
		}
	}

	private boolean isDuplicateKey(Throwable exception) {
		Throwable cause = exception;

		while (cause != null) {
			if (cause instanceof SQLException sqlException) {
				if (sqlException.getErrorCode() == 1062) {
					return true;
				}
			}
			cause = cause.getCause();
		}
		return false;
	}
}
