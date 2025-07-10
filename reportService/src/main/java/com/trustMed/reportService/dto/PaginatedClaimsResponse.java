//com.trustMed.reportService.dto.PaginatedClaimsResponse.java
package com.trustMed.reportService.dto;

import java.util.List;

public class PaginatedClaimsResponse {
 private List<InsuranceClaimDTO> content;
 private int pageNumber;
 private int totalPages;
 private long totalElements;
 private int pageSize;
 private boolean last;

 // Getters and Setters
 public List<InsuranceClaimDTO> getContent() {
     return content;
 }

 public void setContent(List<InsuranceClaimDTO> content) {
     this.content = content;
 }

 public int getPageNumber() {
     return pageNumber;
 }

 public void setPageNumber(int pageNumber) {
     this.pageNumber = pageNumber;
 }

 public int getTotalPages() {
     return totalPages;
 }

 public void setTotalPages(int totalPages) {
     this.totalPages = totalPages;
 }

 public long getTotalElements() {
     return totalElements;
 }

 public void setTotalElements(long totalElements) {
     this.totalElements = totalElements;
 }

 public int getPageSize() {
     return pageSize;
 }

 public void setPageSize(int pageSize) {
     this.pageSize = pageSize;
 }

 public boolean isLast() {
     return last;
 }

 public void setLast(boolean last) {
     this.last = last;
 }
}
