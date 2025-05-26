package com.trustMed.reportService.trustMedDB.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.trustMed.reportService.trustMedDB.entity.TreatingDoctor;

@Service
public interface TreatingDoctorRepository extends JpaRepository<TreatingDoctor, Integer> {

}