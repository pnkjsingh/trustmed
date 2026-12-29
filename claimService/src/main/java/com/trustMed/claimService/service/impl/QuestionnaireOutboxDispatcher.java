package com.trustMed.claimService.service.impl;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.dto.OutboxDispatchResult;
import com.trustMed.claimService.feign.FamilyDoctorFeignClient;
import com.trustMed.claimService.feign.InsuredQuestionnaireFeignClient;
import com.trustMed.claimService.feign.TreatingDoctorFeignClient;

import feign.FeignException;

@Service
public class QuestionnaireOutboxDispatcher {

	private final InsuredQuestionnaireFeignClient insuredClient;

	private final FamilyDoctorFeignClient familyDoctorClient;

	private final TreatingDoctorFeignClient treatingDoctorClient;


	public QuestionnaireOutboxDispatcher(
			InsuredQuestionnaireFeignClient insuredClient,
			FamilyDoctorFeignClient familyDoctorClient,
			TreatingDoctorFeignClient treatingDoctorClient) {

		this.insuredClient = insuredClient;
		this.familyDoctorClient = familyDoctorClient;
		this.treatingDoctorClient = treatingDoctorClient;
	}


	@Transactional(propagation = Propagation.NEVER)
	public OutboxDispatchResult dispatch(
			AcquiredOutboxEvent event) {

		Map<String, String> request = Map.of(
				"claimNumber", event.claimNumber());

		try {
			ResponseEntity<?> response =
					switch (event.questionnaireType()) {

					case INSURED ->
						insuredClient
							.createInsuredQuestionnaire(request);

					case FAMILY_DOCTOR ->
						familyDoctorClient
							.createFamilyDoctorQuestionnaire(request);

					case TREATING_DOCTOR ->
						treatingDoctorClient
							.createTreatingDoctor(request);
				};

			int statusCode = response.getStatusCode().value();

			if (statusCode == 200 || statusCode == 201) {

				return OutboxDispatchResult.success();
			}

			return classifyFailure(statusCode);

		} catch (FeignException exception) {

			return classifyFailure(exception.status());
		}
	}

	private OutboxDispatchResult classifyFailure(
			int statusCode) {

		// Connection failure or network error.
		if (statusCode <= 0) {

			return OutboxDispatchResult.failure(
					true,
					"Questionnaire service connection failed");
		}

		// Temporary HTTP failures.
		if (statusCode == 408 ||
				statusCode == 429 ||
				(statusCode >= 500 && statusCode <= 599)) {

			return OutboxDispatchResult.failure(
					true,
					"Retryable HTTP failure: " + statusCode);
		}

		// Non-retryable client errors.
		if (statusCode >= 400 && statusCode <= 499) {

			return OutboxDispatchResult.failure(
					false,
					"Non-retryable HTTP failure: " + statusCode);
		}

		// Unexpected response.
		return OutboxDispatchResult.failure(
				true,
				"Unexpected HTTP response: " + statusCode);
	}
}