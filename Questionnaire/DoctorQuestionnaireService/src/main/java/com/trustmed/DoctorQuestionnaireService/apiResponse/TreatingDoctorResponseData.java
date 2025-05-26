package com.trustmed.DoctorQuestionnaireService.apiResponse;

import java.util.List;

import com.trustmed.DoctorQuestionnaireService.model.TreatingDoctor;

public class TreatingDoctorResponseData {

	private List<TreatingDoctor> doctors;
	private PaginationInfo pagination;
	
	public List<TreatingDoctor> getDoctors() {
		return doctors;
	}
	public PaginationInfo getPagination() {
		return pagination;
	}
	public void setDoctors(List<TreatingDoctor> doctors) {
		this.doctors = doctors;
	}
	public void setPagination(PaginationInfo pagination) {
		this.pagination = pagination;
	}

}