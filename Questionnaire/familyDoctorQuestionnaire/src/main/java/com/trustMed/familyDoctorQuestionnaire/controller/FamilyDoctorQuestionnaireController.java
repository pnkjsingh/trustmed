package com.trustMed.familyDoctorQuestionnaire.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trustMed.familyDoctorQuestionnaire.dto.FamilyDoctorCreationResult;
import com.trustMed.familyDoctorQuestionnaire.entity.FamilyDoctorQuestionnaire;
import com.trustMed.familyDoctorQuestionnaire.exception.BadRequestException;
import com.trustMed.familyDoctorQuestionnaire.exception.NotFoundException;
import com.trustMed.familyDoctorQuestionnaire.service.FamilyDoctorServices;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@AllArgsConstructor
@RequiredArgsConstructor
@RequestMapping("family/doctor/questionnaire")
public class FamilyDoctorQuestionnaireController {

	@Autowired
	private FamilyDoctorServices doctorServices;

	@PostMapping("/create")
	public ResponseEntity<?> createFamilyDoctorQuestionnaire(
			@RequestBody FamilyDoctorQuestionnaire doctorQuestionnaire) {

		try {
			FamilyDoctorCreationResult result =
					doctorServices.createFDoctorQuestionnaire(
							doctorQuestionnaire
					);

			HttpStatus status = result.created()
					? HttpStatus.CREATED
					: HttpStatus.OK;

			return ResponseEntity.status(status)
					.body(result.questionnaire());

		} catch (BadRequestException exception) {

			return ResponseEntity.badRequest()
					.body(Map.of("message", exception.getMessage()));

		} catch (Exception exception) {

			log.error(
					"Failed to create family doctor questionnaire",
					exception
			);

			return ResponseEntity.status(
					HttpStatus.INTERNAL_SERVER_ERROR
			).body(Map.of(
					"message",
					"Failed to create family doctor questionnaire"
			));
	    }
	}
	@GetMapping("/allRecords")
	public ResponseEntity<List<FamilyDoctorQuestionnaire>> getAllInsuredRecords(){

		return ResponseEntity.ok(doctorServices.getAllRecords());

	}

	@GetMapping("/get/{id}")
	public ResponseEntity<Optional<FamilyDoctorQuestionnaire>> getinsuredQuestionnaireById(@PathVariable int id){
		Optional<FamilyDoctorQuestionnaire> result=doctorServices.getRecordById(id);
		return ResponseEntity.ok(result);
	}

	@PutMapping("update/{id}")
	public ResponseEntity<FamilyDoctorQuestionnaire> updateinsuredQuestionnaire(@PathVariable int id, @RequestBody FamilyDoctorQuestionnaire doctorQuestionnaire){
		Optional<FamilyDoctorQuestionnaire> result= doctorServices.updateFDoctorRecord(id, doctorQuestionnaire);

		return result.map(ResponseEntity::ok).orElseThrow(()->new NotFoundException("Record Not Found"));

	}

}
