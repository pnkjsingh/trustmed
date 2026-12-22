package com.trustMed.claimService.repository;

import org.springframework.stereotype.Repository;

import com.trustMed.claimService.bean.Claim;

import jakarta.persistence.EntityManager;

//Why create a separate repository?
//We need to differentiate between creating a new claim and updating an existing claim.

@Repository
public class ClaimInsertRepository {

	private final EntityManager entityManager;

	public ClaimInsertRepository(
			EntityManager entityManager) {

		this.entityManager = entityManager;
	}

	public Claim insert(Claim claim) {

		entityManager.persist(claim);

		entityManager.flush();

		return claim;
	}
}