package com.trustmed.DoctorQuestionnaireService.apiResponse;

import java.util.List;

import com.trustmed.DoctorQuestionnaireService.model.InsuredQuestionnaire;

public class InsuredResponseData {
	
	private List<InsuredQuestionnaire> doctors;
	private PaginationInfo pagination;
	
	public List<InsuredQuestionnaire> getDoctors() {
		return doctors;
	}
	public PaginationInfo getPagination() {
		return pagination;
	}
	public void setDoctors(List<InsuredQuestionnaire> doctors) {
		this.doctors = doctors;
	}
	public void setPagination(PaginationInfo pagination) {
		this.pagination = pagination;
	}
}