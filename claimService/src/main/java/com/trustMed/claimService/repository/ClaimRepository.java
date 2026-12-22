package com.trustMed.claimService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trustMed.claimService.bean.Claim;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, String> {
	// Fetch all claims along with insurance details
	@Query("""
			SELECT c
			FROM Claim c
			JOIN FETCH c.insurance
			""")
	List<Claim> findAllWithInsurance();


	// Fetch a specific claim along with insurance details
	@Query("""
			SELECT c
			FROM Claim c
			JOIN FETCH c.insurance
			WHERE c.claimNumber = :claimNumber
			""")
	Optional<Claim> findByClaimNumberWithInsurance(
			@Param("claimNumber") String claimNumber
	);

}
