package com.trustmed.userService.repository;

import org.springframework.stereotype.Repository;

import com.trustmed.userService.entity.User;

import jakarta.persistence.EntityManager;

@Repository
public class UserInsertRepository {

	private final EntityManager entityManager;

	public UserInsertRepository(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	public User insert(User user) {
		entityManager.persist(user);
		entityManager.flush();
		return user;
	}
}