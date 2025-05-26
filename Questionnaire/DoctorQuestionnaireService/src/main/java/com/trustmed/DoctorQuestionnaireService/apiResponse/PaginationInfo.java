package com.trustmed.DoctorQuestionnaireService.apiResponse;

public class PaginationInfo {
	
	private int currentPage;
	private int totalPages;
	private long totalRecords;
	
	public int getCurrentPage() {
		return currentPage;
	}
	public int getTotalPages() {
		return totalPages;
	}
	public long getTotalRecords() {
		return totalRecords;
	}
	public void setCurrentPage(int currentPage) {
		this.currentPage = currentPage;
	}
	public void setTotalPages(int totalPages) {
		this.totalPages = totalPages;
	}
	public void setTotalRecords(long totalRecords) {
		this.totalRecords = totalRecords;
	}

	// Getters and setters
	
	

}
