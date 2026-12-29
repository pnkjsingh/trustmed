package com.trustMed.claimService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import com.trustMed.claimService.bean.Claim;

import jakarta.persistence.LockModeType;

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
			WHERE c.deleted = false
			""")
	List<Claim> findAllWithInsurance();


	// Fetch a specific claim along with insurance details
	@Query("""
			SELECT c
			FROM Claim c
			JOIN FETCH c.insurance
			WHERE c.claimNumber = :claimNumber
			 AND c.deleted = false
			""")
	Optional<Claim> findByClaimNumberWithInsurance(
			@Param("claimNumber") String claimNumber
	);

	List<Claim> findByDeletedFalse();

	Optional<Claim> findByClaimNumberAndDeletedFalse(
			String claimNumber);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
	        SELECT c
	        FROM Claim c
	        WHERE c.claimNumber = :claimNumber
	        """)
	Optional<Claim> lockClaimForDeletion(
	        @Param("claimNumber") String claimNumber);
}
