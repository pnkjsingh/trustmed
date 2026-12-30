package com.trustmed.userService.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.repository.UserInsertRepository;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
class UserInsertRepositoryTest {

	@Mock
	private EntityManager entityManager;

	@InjectMocks
	private UserInsertRepository userInsertRepository;

	// TC-UC-005
	@Test
	void shouldPersistAndFlushNewUser() {

		User user = new User();

		user.setUserName("investigator01");

		User result = userInsertRepository.insert(user);

		assertThat(result).isSameAs(user);

		InOrder inOrder = inOrder(entityManager);

		inOrder.verify(entityManager).persist(user);

		inOrder.verify(entityManager).flush();

		verify(entityManager, never()).merge(any(User.class));

		verifyNoMoreInteractions(entityManager);
	}

	// TC-UC-006
	@Test
	void shouldNotFlushWhenPersistFails() {

		User user = new User();

		user.setUserName("investigator01");

		EntityExistsException expectedException =
				new EntityExistsException(
						"Simulated existing entity");

		doThrow(expectedException)
			.when(entityManager)
				.persist(user);

		assertThatThrownBy(() ->
			userInsertRepository.insert(user))
				.isSameAs(expectedException);

		verify(entityManager).persist(user);

		verify(entityManager, never()).flush();

		verify(entityManager, never())
			.merge(any(User.class));
	}
}