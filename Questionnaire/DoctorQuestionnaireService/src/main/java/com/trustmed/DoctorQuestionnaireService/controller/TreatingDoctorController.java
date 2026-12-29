package com.trustmed.DoctorQuestionnaireService.controller;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import com.trustmed.DoctorQuestionnaireService.apiResponse.PaginationInfo;
import com.trustmed.DoctorQuestionnaireService.apiResponse.TreatingDoctorResponseData;
import com.trustmed.DoctorQuestionnaireService.dto.TreatingDoctorCreationResult;
import com.trustmed.DoctorQuestionnaireService.entity.TreatingDoctor;
import com.trustmed.DoctorQuestionnaireService.service.TreatingDoctorService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@AllArgsConstructor
@RequiredArgsConstructor
@RequestMapping("treating/dr/questionnaire")
public class TreatingDoctorController {

	@Autowired
	private TreatingDoctorService doctorService;

	private static final Logger logger = LoggerFactory.getLogger(TreatingDoctorController.class);

	@PostMapping("/create")
	public ResponseEntity<ApiResponse<TreatingDoctor>> createTreatingDoctor(
			@Valid @RequestBody TreatingDoctor treatingDoctor) {

		TreatingDoctorCreationResult result =
				doctorService.createTreatingDoctorRecord(treatingDoctor);

		HttpStatus status = result.created()
				? HttpStatus.CREATED
				: HttpStatus.OK;

		String message = result.created()
				? "Treating doctor record created successfully"
				: "Treating doctor record already exists";

		ApiResponse<TreatingDoctor> response = new ApiResponse<>();

		response.setStatusCode(status.value());
		response.setMessage(message);
		response.setTimestamp(Instant.now());
		response.setData(result.questionnaire());

		logger.info("Treating doctor creation completed with status: {}",
				status.value());

		return ResponseEntity.status(status).body(response);
	}

/*	@PostMapping("/create")
	ResponseEntity<ApiResponse<TreatingDoctor>> createTreatingDoctor(@Valid @RequestBody TreatingDoctor treatingDoctor){

		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Creating Treating doctor record ");

		TreatingDoctor result =  doctorService.createTreatingDoctorRecord(treatingDoctor);
		ApiResponse<TreatingDoctor> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.CREATED.value());
		response.setMessage("Treating doctor record created successfully!");
		logger.info("Treating doctor record created successfully! ");
		response.setTimestamp(Instant.now());
		response.setData(result);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
*/

	@GetMapping("/getAll")
	public ResponseEntity<ApiResponse<TreatingDoctorResponseData>> getAllTreatingDoctors(@RequestParam(defaultValue = "0") int page) {
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");

		long totalRecords = doctorService.countAllTreatingRecord();
		int pageSize = totalRecords <= 50 ? (int) totalRecords : 50;

		Pageable pageable = PageRequest.of(page, pageSize);
		logger.info("counting totale number of pages, since 1 page contains only 50 records");
		Page<TreatingDoctor> doctorPage = doctorService.getAllTreatingDoctors(pageable);
		logger.info("total pages are", doctorPage);

		// Prepare pagination info
		PaginationInfo pagination = new PaginationInfo();
		pagination.setCurrentPage(doctorPage.getNumber());
		pagination.setTotalPages(doctorPage.getTotalPages());
		pagination.setTotalRecords(totalRecords);

		// Wrap data
		TreatingDoctorResponseData responseData = new TreatingDoctorResponseData();
		responseData.setDoctors(doctorPage.getContent());
		responseData.setPagination(pagination);

		// Prepare API response
		ApiResponse<TreatingDoctorResponseData> response = new ApiResponse<>();
		response.setStatusCode(200);
		response.setMessage(doctorPage.isEmpty() ? "No treating doctors found." : "Treating doctors fetched successfully");
		response.setTimestamp(Instant.now());
		response.setData(responseData);

		return ResponseEntity.ok(response);
	}

//	@GetMapping("/get/{id}")
	@GetMapping("/get/{claimNumber}")
//	public ResponseEntity<ApiResponse<Object>> getTreatingDoctorById(@PathVariable int id){
	public ResponseEntity<ApiResponse<Object>> getTreatingDoctorById(@PathVariable String claimNumber){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		ApiResponse<Object> response = new ApiResponse<>();
		response.setTimestamp(Instant.now());
		logger.info("Fetching Treating Doctor record for claim {}", claimNumber);

//		TreatingDoctor doctor = doctorService.getTreatingDoctorRecordById(id);
		TreatingDoctor doctor = doctorService.getTreatingDoctorRecordByClaimNumber(claimNumber);

	    if (doctor != null) {
			response.setStatusCode(200);
			response.setMessage("Treating doctor record fetched successfully! ");
			logger.info("Treating doctor record fetched successfully! ");
			response.setData(doctor);
		} else {
			response.setStatusCode(404);
			response.setMessage("No treating doctor found for claim: " + claimNumber);
			logger.error("No treating doctor found for claim: {}", claimNumber);
			response.setData(null);
		}
		return ResponseEntity.ok(response);
	}

	@PutMapping("/update/{id}")
	public ResponseEntity<ApiResponse<TreatingDoctor>> updateTreatingDoctor(
			@PathVariable int id, @RequestBody TreatingDoctor treatingDoctorRequest) {
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
		logger.info("Updating treating doctor record with id {}", id);

		TreatingDoctor updatedDoctor = doctorService.UpdateTreatingDoctorRecord(id, treatingDoctorRequest);
		ApiResponse<TreatingDoctor> response = new ApiResponse<>();

		response.setStatusCode(200);
		response.setMessage("Treating doctor updated successfully! ");
		response.setTimestamp(Instant.now());
		response.setData(updatedDoctor);

		return ResponseEntity.ok(response);
	}
}
