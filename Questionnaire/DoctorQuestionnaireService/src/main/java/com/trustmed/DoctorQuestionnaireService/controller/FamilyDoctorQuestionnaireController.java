package com.trustmed.DoctorQuestionnaireService.controller;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trustmed.DoctorQuestionnaireService.apiResponse.ApiResponse;
import com.trustmed.DoctorQuestionnaireService.apiResponse.FamilyDoctorResponseData;
import com.trustmed.DoctorQuestionnaireService.apiResponse.PaginationInfo;
import com.trustmed.DoctorQuestionnaireService.model.FamilyDoctorQuestionnaire;
import com.trustmed.DoctorQuestionnaireService.service.FamilyDoctorQuestionnaireService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequiredArgsConstructor
@RequestMapping("family/doctor/questionnaire")
public class FamilyDoctorQuestionnaireController {
	
	@Autowired
	FamilyDoctorQuestionnaireService familyDoctorService;
	
	private static final Logger logger = LoggerFactory.getLogger(FamilyDoctorQuestionnaireController.class);

	@PostMapping("/create")
	ResponseEntity<ApiResponse<FamilyDoctorQuestionnaire>> createTreatingDoctor(@Valid @RequestBody FamilyDoctorQuestionnaire familyDoctorQuestionnaire){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Creating family doctor record ");

		FamilyDoctorQuestionnaire result =  familyDoctorService.createFamilyDoctorRecord(familyDoctorQuestionnaire);

		ApiResponse<FamilyDoctorQuestionnaire> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.CREATED.value());
		response.setMessage("family doctor record created successfully!");
		logger.info("family doctor record created successfully! ");
		response.setTimestamp(Instant.now());
		response.setData(result);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/allRecords")
	public ResponseEntity<ApiResponse<FamilyDoctorResponseData>> getAllTreatingDoctors(@RequestParam(defaultValue = "0") int page) {
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		long totalRecords = familyDoctorService.countAllFamilyRecord();
		int pageSize = totalRecords <= 50 ? (int) totalRecords : 50;
		
		Pageable pageable = PageRequest.of(page, pageSize);
		logger.info("counting totale number of pages, since 1 page contains only 50 records");
		Page<FamilyDoctorQuestionnaire> totalPage = familyDoctorService.getAllFamilyDoctors(pageable);
		logger.info("total pages are", totalPage);

		// Prepare pagination info
		PaginationInfo pagination = new PaginationInfo();
		pagination.setCurrentPage(totalPage.getNumber());
		pagination.setTotalPages(totalPage.getTotalPages());
		pagination.setTotalRecords(totalRecords);
		
		// Wrap data
		FamilyDoctorResponseData responseData = new FamilyDoctorResponseData();
		responseData.setDoctors(totalPage.getContent());
		responseData.setPagination(pagination);
		
		// Prepare API response
		ApiResponse<FamilyDoctorResponseData> response = new ApiResponse<>();
		response.setStatusCode(200);
		response.setMessage(totalPage.isEmpty() ? "No Family doctors found." : "Family doctors fetched successfully");
		response.setTimestamp(Instant.now());
		response.setData(responseData);
		
		return ResponseEntity.ok(response);
	}
	
//	@GetMapping("/get/{id}")
//	public ResponseEntity<ApiResponse<Object>> getAllFamilyDoctorRecord(@PathVariable int id){
	@GetMapping("/get/{claimNumber}")
	public ResponseEntity<ApiResponse<Object>> getAllFamilyDoctorRecord(@PathVariable String claimNumber){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		
		ApiResponse<Object> response = new ApiResponse<>();
		response.setTimestamp(Instant.now());
		logger.info("Fetching Family Doctor record for claimNumber {}", claimNumber);
//		FamilyDoctorQuestionnaire doctor = familyDoctorService.getFamilyDoctorRecordById(id);
		FamilyDoctorQuestionnaire doctor = familyDoctorService.getFamilyDoctorRecordByClaimNumber(claimNumber);

	    if (doctor != null) {
			response.setStatusCode(200);
			response.setMessage("Family doctor record fetched successfully! ");
			logger.info("Family doctor record fetched successfully! ");
			response.setData(doctor);
		} else {
			response.setStatusCode(404);
			response.setMessage("No Family doctor found for claimNumber: " + claimNumber);
			logger.error("No Family doctor found for claimNumber: {} ", claimNumber);
			response.setData(null);
		}
		
		return ResponseEntity.ok(response);
	}

	@PutMapping("update/{id}")
	public ResponseEntity<ApiResponse<FamilyDoctorQuestionnaire>> updateinsuredQuestionnaire(@PathVariable int id, 
			@RequestBody FamilyDoctorQuestionnaire familyDoctorQuestionnaire){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Updating Family Doctor record with id {}", id);

		FamilyDoctorQuestionnaire result= familyDoctorService.updateFamilyDoctorRecord(id, familyDoctorQuestionnaire);
		ApiResponse<FamilyDoctorQuestionnaire> response=new ApiResponse<>();
		logger.info("Family doctor updated successfully! ");
		response.setStatusCode(HttpStatus.OK.value());
		response.setMessage("Family doctor updated successfully! ");
		response.setTimestamp(Instant.now());
		response.setData(result);
		return ResponseEntity.ok(response);		
	}
}