package com.trustmed.DoctorQuestionnaireService.apiResponse;

import java.util.List;

import com.trustmed.DoctorQuestionnaireService.model.FamilyDoctorQuestionnaire;

public class FamilyDoctorResponseData {
	
	private List<FamilyDoctorQuestionnaire> doctors;
	private PaginationInfo pagination;
	
	public List<FamilyDoctorQuestionnaire> getDoctors() {
		return doctors;
	}
	public PaginationInfo getPagination() {
		return pagination;
	}
	public void setDoctors(List<FamilyDoctorQuestionnaire> doctors) {
		this.doctors = doctors;
	}
	public void setPagination(PaginationInfo pagination) {
		this.pagination = pagination;
	}
}