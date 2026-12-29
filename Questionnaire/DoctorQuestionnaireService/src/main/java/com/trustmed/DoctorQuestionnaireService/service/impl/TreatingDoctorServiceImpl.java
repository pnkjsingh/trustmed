package com.trustmed.DoctorQuestionnaireService.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustmed.DoctorQuestionnaireService.service.TreatingDoctorService;
import com.trustmed.DoctorQuestionnaireService.util.MySqlExceptionUtils;
import com.trustmed.DoctorQuestionnaireService.exception.NotFoundException;
import com.trustmed.DoctorQuestionnaireService.repository.TreatingDoctorRepository;
import com.trustmed.DoctorQuestionnaireService.dto.TreatingDoctorCreationResult;
import com.trustmed.DoctorQuestionnaireService.entity.TreatingDoctor;
import com.trustmed.DoctorQuestionnaireService.exception.BadRequestException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TreatingDoctorServiceImpl implements TreatingDoctorService {

	@Autowired
	private TreatingDoctorRepository doctorRepository;

	@Override
	@Transactional(propagation = Propagation.NEVER)
	public TreatingDoctorCreationResult createTreatingDoctorRecord(
			TreatingDoctor treatingDoctor) {

	// 1. Validate claim number
	if (treatingDoctor == null
			|| treatingDoctor.getClaimNumber() == null
			|| treatingDoctor.getClaimNumber().trim().isBlank()) {

		throw new BadRequestException("Claim number is required");
	}

	// 2. Reject client-generated ID
	if (treatingDoctor.getId() != null) {
		throw new BadRequestException(
				"ID must not be provided during creation");
	}

	// 3. Normalize claim number
	String claimNumber = treatingDoctor.getClaimNumber().trim();

	if (claimNumber.length() > 255) {
		throw new BadRequestException("Claim number is too long");
	}

	treatingDoctor.setClaimNumber(claimNumber);

	// 4. Sequential idempotency
	Optional<TreatingDoctor> existingDoctor =
			doctorRepository.findByClaimNumber(claimNumber);

	if (existingDoctor.isPresent()) {

		return new TreatingDoctorCreationResult(
				existingDoctor.get(), false);
	}

	try {

		// 5. Insert new questionnaire
		TreatingDoctor saved =
				doctorRepository.saveAndFlush(treatingDoctor);

		return new TreatingDoctorCreationResult(saved, true);

	} catch (DataIntegrityViolationException exception) {

		// 6. Concurrent duplicate protection
		if (MySqlExceptionUtils.isDuplicateKey(exception)) {

			Optional<TreatingDoctor> concurrentRecord =
					doctorRepository.findByClaimNumber(claimNumber);

			if (concurrentRecord.isPresent()) {

				return new TreatingDoctorCreationResult(
						concurrentRecord.get(), false);
			}
		}

		// 7. Propagate unexpected database failures
		throw exception;
	}
}

	@Override
	public TreatingDoctor getTreatingDoctorRecordById(int id) {
		if(id<=0) {
			throw new BadRequestException("Invalid ID: "+id);
		}
		return doctorRepository.findById(id).orElse(null);
	}

	public TreatingDoctor getTreatingDoctorRecordByClaimNumber(String claimNumber) {

		return doctorRepository.findByClaimNumber(claimNumber).orElseThrow(()-> new NotFoundException(claimNumber));
	}

	@Override
	public TreatingDoctor UpdateTreatingDoctorRecord(int id, TreatingDoctor treatingDoctor) {
			TreatingDoctor doctor= doctorRepository.findById(id).orElseThrow(()->new NotFoundException("Record not found with Id: "+id));

		doctor.setCaseType(treatingDoctor.getCaseType());
		doctor.setHospitalName(treatingDoctor.getHospitalName());
		doctor.setChiefComplained(treatingDoctor.getChiefComplained());
		doctor.setComplaintsDuration(treatingDoctor.getComplaintsDuration());

		doctor.setDoctorName(treatingDoctor.getDoctorName());
		doctor.setDiagnosisAsPerDoctor(treatingDoctor.getDiagnosisAsPerDoctor());
		doctor.setTestsBeforeOrDuringHospitalization(treatingDoctor.getTestsBeforeOrDuringHospitalization());

		doctor.setRoomRentPerDay(treatingDoctor.getRoomRentPerDay());
		doctor.setRoomType(treatingDoctor.getRoomType());

		doctor.setPaymentMode(treatingDoctor.getPaymentMode());
		doctor.setTotalHospitalBill(treatingDoctor.getTotalHospitalBill());
		doctor.setHospitalBillDiscount(treatingDoctor.getHospitalBillDiscount());

		doctor.setIdentityProof(treatingDoctor.getIdentityProof());
		doctor.setIdNumber(treatingDoctor.getIdNumber());

		doctor.setDischargeDate(treatingDoctor.getDischargeDate());
		doctor.setQuestionnaireDate(treatingDoctor.getQuestionnaireDate());
		doctor.setAdmissionDate(treatingDoctor.getAdmissionDate());

		doctor.setArthritis(treatingDoctor.getArthritis());
		doctor.setArthritisSince(treatingDoctor.getArthritisSince());
		doctor.setArthritisTreatment(treatingDoctor.getArthritisTreatment());

		doctor.setCancer(treatingDoctor.getCancer());
		doctor.setCancerSince(treatingDoctor.getCancerSince());
		doctor.setCancerTreatment(treatingDoctor.getCancerTreatment());

		doctor.setCkd(treatingDoctor.getCkd());
		doctor.setCkdSince(treatingDoctor.getCkdSince());
		doctor.setCkdTreatment(treatingDoctor.getCkdTreatment());

		doctor.setDiabetesMellitus(treatingDoctor.getDiabetesMellitus());
		doctor.setDiabetesSince(treatingDoctor.getDiabetesSince());
		doctor.setDiabetesTreatment(treatingDoctor.getDiabetesTreatment());

		doctor.setHbpSince(treatingDoctor.getHbpSince());
		doctor.setHbpTreatment(treatingDoctor.getHbpTreatment());
		doctor.setHeartDisease(treatingDoctor.getHeartDisease());

		doctor.setHeartDiseaseSince(treatingDoctor.getHeartDiseaseSince());
		doctor.setHeartDiseaseTreatment(treatingDoctor.getHeartDiseaseTreatment());
		doctor.setHighBloodPressure(treatingDoctor.getHighBloodPressure());

		doctor.setNeurologicalIllness(treatingDoctor.getNeurologicalIllness());
		doctor.setNeurologicalIllnessSince(treatingDoctor.getNeurologicalIllnessSince());
		doctor.setNeurologicalIllnessTreatment(treatingDoctor.getNeurologicalIllnessTreatment());

		doctor.setOtherDisease(treatingDoctor.getOtherDisease());
		doctor.setOtherDiseaseSince(treatingDoctor.getOtherDiseaseSince());
		doctor.setOtherDiseaseTreatment(treatingDoctor.getOtherDiseaseTreatment());

		doctor.setRespiratoryIllness(treatingDoctor.getRespiratoryIllness());
		doctor.setRiSince(treatingDoctor.getRiSince());
		doctor.setRiTreatment(treatingDoctor.getRiTreatment());

		doctor.setThyroidIllness(treatingDoctor.getThyroidIllness());
		doctor.setThyroidIllnessSince(treatingDoctor.getThyroidIllnessSince());
		doctor.setThyroidIllnessTreatment(treatingDoctor.getThyroidIllnessTreatment());

		doctor.setAlcoholSmokingTobacco(treatingDoctor.getAlcoholSmokingTobacco());
		doctor.setDescription(treatingDoctor.getDescription());

		return doctorRepository.save(doctor);
	}

	@Override
	public long countAllTreatingRecord() {
		// TODO Auto-generated method stub
		return doctorRepository.count();
	}

	@Override
	public Page<TreatingDoctor> getAllTreatingDoctors(Pageable pageable) {
		return doctorRepository.findAll(pageable);
	}

}