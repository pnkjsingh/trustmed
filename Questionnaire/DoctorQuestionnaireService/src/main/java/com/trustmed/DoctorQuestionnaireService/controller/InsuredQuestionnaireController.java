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
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.trustmed.DoctorQuestionnaireService.apiResponse.ApiResponse;
import com.trustmed.DoctorQuestionnaireService.apiResponse.InsuredResponseData;
import com.trustmed.DoctorQuestionnaireService.apiResponse.PaginationInfo;
import com.trustmed.DoctorQuestionnaireService.model.InsuredQuestionnaire;
import com.trustmed.DoctorQuestionnaireService.service.InsuredQuestionnaireService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

@Controller
@AllArgsConstructor
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("insured/questionnaire")
public class InsuredQuestionnaireController {
	
	@Autowired
	InsuredQuestionnaireService insuredQuestionnaireService;
	
	private static final Logger logger = LoggerFactory.getLogger(InsuredQuestionnaireController.class);
	
	@PostMapping("/create")
	ResponseEntity<ApiResponse<InsuredQuestionnaire>> createInsuredQuestionnaire(@Valid @RequestBody InsuredQuestionnaire insuredQuestionnaire){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Creating insured record with claimNumber: {}", insuredQuestionnaire);

		ApiResponse<InsuredQuestionnaire> response = new ApiResponse<>();
		InsuredQuestionnaire result =  insuredQuestionnaireService.createInsuredQuestionnaire(insuredQuestionnaire);
		
		response.setStatusCode(HttpStatus.CREATED.value());
		logger.info("insured record created successfully!");
		response.setMessage("insured record created successfully!");
		response.setTimestamp(Instant.now());
		response.setData(result);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
/*	@GetMapping("/allRecords")
	public ResponseEntity<List<InsuredQuestionnaire>> getAllInsuredRecords(){
		
		return ResponseEntity.ok(insuredQuestionnaireService.getAllInsuredRecords());
		
	}
*/
	
	@GetMapping("/allRecords")
	public ResponseEntity<ApiResponse<InsuredResponseData>> getAllInsuredRecords(@RequestParam(defaultValue = "0") int page) {
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		
		long totalRecords = insuredQuestionnaireService.countAllInsuredRecord();
		int pageSize = totalRecords <= 50 ? (int) totalRecords : 50;
		
		Pageable pageable = PageRequest.of(page, pageSize);
		logger.info("counting totale number of pages, since 1 page contains only 50 records");
		Page<InsuredQuestionnaire> totalPage = insuredQuestionnaireService.getAllInsuredRecords(pageable);
		logger.info("total pages are", totalPage);
		// Prepare pagination info
		PaginationInfo pagination = new PaginationInfo();
		pagination.setCurrentPage(totalPage.getNumber());
		pagination.setTotalPages(totalPage.getTotalPages());
		pagination.setTotalRecords(totalRecords);
		
		// Wrap data
		InsuredResponseData responseData = new InsuredResponseData();
		responseData.setDoctors(totalPage.getContent());
		responseData.setPagination(pagination);
		
		// Prepare API response
		ApiResponse<InsuredResponseData> response = new ApiResponse<>();
		response.setStatusCode(200);
		response.setMessage(totalPage.isEmpty() ? "Insured questionnaire not found." : "Insured questionnaire fetched successfully");
		response.setTimestamp(Instant.now());
		response.setData(responseData);
		
		return ResponseEntity.ok(response);
	}

	
/*	
	@GetMapping("/get/{id}")
	public ResponseEntity<Optional<InsuredQuestionnaire>> getinsuredQuestionnaireById(@PathVariable int id){
		Optional<InsuredQuestionnaire> result=insuredQuestionnaireService.getInsuredById(id);
		return ResponseEntity.ok(result);
	}
*/
	
//	@GetMapping("/get/{id}")
//	public ResponseEntity<ApiResponse<Object>> getinsuredQuestionnaireById(@PathVariable int id){
	@GetMapping("/get/{claimNumber}")
	public ResponseEntity<ApiResponse<Object>> getinsuredQuestionnaireById(@PathVariable String claimNumber){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Updating Insured record with id {}", claimNumber);
		
		ApiResponse<Object> response = new ApiResponse<>();
		response.setTimestamp(Instant.now());
//		InsuredQuestionnaire result=insuredQuestionnaireService.getInsuredById(id);
		InsuredQuestionnaire result=insuredQuestionnaireService.getInsuredRecordByClaimNumber(claimNumber);
	
	    if (result != null) {
			response.setStatusCode(200);
			response.setMessage("Insured record fetched successfully");
			response.setData(result);
			logger.info("Insured record fetched successfully");
		} else {
			response.setStatusCode(404);
			response.setMessage("No Insured record found for Id: " + claimNumber);
			response.setData(null);
			logger.error("No Insured record found for ID: {}", claimNumber);
		}
		
		return ResponseEntity.ok(response);
	}

/*	@PutMapping("update/{id}")
	public ResponseEntity<InsuredQuestionnaire> updateinsuredQuestionnaire(@PathVariable int id, @RequestBody InsuredQuestionnaire insuredQuestionnaire){
		Optional<InsuredQuestionnaire> result= insuredQuestionnaireService.updateInsuredRecord(id, insuredQuestionnaire);
				
		return result.map(ResponseEntity::ok).orElseThrow(()->new NotFoundException("Record Not Found"));
		
	}
*/
	@PutMapping("update/{id}")
	public ResponseEntity<ApiResponse<InsuredQuestionnaire>> updateinsuredQuestionnaire(@PathVariable int id, 
					@RequestBody InsuredQuestionnaire insuredQuestionnaire){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Updating Insured Questionnaire:");
		InsuredQuestionnaire result= insuredQuestionnaireService.updateInsuredRecord(id, insuredQuestionnaire);
		logger.info("Insured Questionnaire updated successfully! ");
		ApiResponse<InsuredQuestionnaire> response=new ApiResponse<>();
		response.setStatusCode(HttpStatus.OK.value());
		response.setMessage("Insured Questionnaire updated successfully! ");
		response.setTimestamp(Instant.now());
		response.setData(result);
		return ResponseEntity.ok(response);		
	}
}