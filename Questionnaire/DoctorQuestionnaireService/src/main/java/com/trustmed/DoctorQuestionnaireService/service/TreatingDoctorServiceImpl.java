package com.trustmed.DoctorQuestionnaireService.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.trustmed.DoctorQuestionnaireService.model.TreatingDoctor;
import com.trustmed.DoctorQuestionnaireService.repositort.TreatingDoctorRepository;
import com.trustmed.DoctorQuestionnaireService.exception.NotFoundException;
import com.trustmed.DoctorQuestionnaireService.exception.BadRequestException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TreatingDoctorServiceImpl implements TreatingDoctorService {

	@Autowired
	private TreatingDoctorRepository doctorRepository;
	
	public TreatingDoctor createTreatingDoctorRecord(TreatingDoctor treatingDoctor){
		Optional<TreatingDoctor> existingDoctor = doctorRepository.findByClaimNumber(treatingDoctor.getClaimNumber());
//		check record already present or not
		if (existingDoctor.isPresent()) {
			throw new BadRequestException("Treating doctor record already exists with claim number: " + treatingDoctor.getClaimNumber());
		}
		//save new records
		return doctorRepository.save(treatingDoctor);
	}
	
	/*
	@Override
	public Optional<TreatingDoctor> getTreatingDoctorRecordById(int id) {
		if(id<0) {
			throw new BadRequestException("Invalid ID: "+id);
		}
		Optional<TreatingDoctor> result= doctorRepository.findById(id);
		
		if(result.isEmpty()) {
			throw new NotFoundException("Record not Found with given id: "+id);
		}
		return result;
	}
	*/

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
//	public Optional<TreatingDoctor> UpdateTreatingDoctorRecord(int id, TreatingDoctor treatingDoctor) {
//		Optional<TreatingDoctor> result= doctorRepository.findById(id);
	
	public TreatingDoctor UpdateTreatingDoctorRecord(int id, TreatingDoctor treatingDoctor) {
			TreatingDoctor doctor= doctorRepository.findById(id).orElseThrow(()->new NotFoundException("Record not found with Id: "+id));

//		if(result.isPresent()) {
//			return result.map(doctor->{
//			Update Fields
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

				doctor.setArthritis(treatingDoctor.isArthritis());
				doctor.setArthritisSince(treatingDoctor.getArthritisSince());
				doctor.setArthritisTreatment(treatingDoctor.getArthritisTreatment());
				
				doctor.setCancer(treatingDoctor.isCancer());
				doctor.setCancerSince(treatingDoctor.getCancerSince());
				doctor.setCancerTreatment(treatingDoctor.getCancerTreatment());

				doctor.setCkd(treatingDoctor.isCkd());
				doctor.setCkdSince(treatingDoctor.getCkdSince());
				doctor.setCkdTreatment(treatingDoctor.getCkdTreatment());

				doctor.setDiabetesMellitus(treatingDoctor.isDiabetesMellitus());
				doctor.setDiabetesSince(treatingDoctor.getDiabetesSince());
				doctor.setDiabetesTreatment(treatingDoctor.getDiabetesTreatment());

				doctor.setHbpSince(treatingDoctor.getHbpSince());
				doctor.setHbpTreatment(treatingDoctor.getHbpTreatment());
				doctor.setHeartDisease(treatingDoctor.isHeartDisease());

				doctor.setHeartDiseaseSince(treatingDoctor.getHeartDiseaseSince());
				doctor.setHeartDiseaseTreatment(treatingDoctor.getHeartDiseaseTreatment());
				doctor.setHighBloodPressure(treatingDoctor.isHighBloodPressure());

				doctor.setNeurologicalIllness(treatingDoctor.isNeurologicalIllness());
				doctor.setNeurologicalIllnessSince(treatingDoctor.getNeurologicalIllnessSince());
				doctor.setNeurologicalIllnessTreatment(treatingDoctor.getNeurologicalIllnessTreatment());

				doctor.setOtherDisease(treatingDoctor.isOtherDisease());
				doctor.setOtherDiseaseSince(treatingDoctor.getOtherDiseaseSince());
				doctor.setOtherDiseaseTreatment(treatingDoctor.getOtherDiseaseTreatment());

				doctor.setRespiratoryIllness(treatingDoctor.isRespiratoryIllness());
				doctor.setRiSince(treatingDoctor.getRiSince());
				doctor.setRiTreatment(treatingDoctor.getRiTreatment());

				doctor.setThyroidIllness(treatingDoctor.isThyroidIllness());
				doctor.setThyroidIllnessSince(treatingDoctor.getThyroidIllnessSince());
				doctor.setThyroidIllnessTreatment(treatingDoctor.getThyroidIllnessTreatment());

				doctor.setAlcoholSmokingTobacco(treatingDoctor.getAlcoholSmokingTobacco());
				doctor.setDescription(treatingDoctor.getDescription());
				
				return doctorRepository.save(doctor);
				
//			});
//		}
//		else {
//			throw new NotFoundException("Record not found with Id: "+id);
//		}
	}

/*	@Override
	public List<TreatingDoctor> getAllTreatingDoctorRecords() {
		 List<TreatingDoctor> result=doctorRepository.findAll();
//26/04/25
//		 if(result.isEmpty()) {
//			 throw new NotFoundException(" Record not present");
//		 }
		 return result;
	}
*/
	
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