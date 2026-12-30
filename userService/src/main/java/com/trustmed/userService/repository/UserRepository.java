package com.trustmed.userService.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;

import feign.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface UserRepository extends JpaRepository<User, String>{

	Optional<User> findByEmail(String email);

	List<User> findByActive(Active status);

	@Query("SELECT u.fullName FROM User u WHERE u.fullName IS NOT NULL")
	List<String> findAllFullNames();
//	use above or below both are same.
//	List<String> findByFullNameIsNotNull();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
	    SELECT u
	    FROM User u
	    WHERE u.userName = :userName
	    """)
	Optional<User> findByUserNameForUpdate(
	        @Param("userName") String userName);


	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
	    SELECT u
	    FROM User u
	    WHERE u.role = :role
	    ORDER BY u.userName
	    """)
	List<User> findAllByRoleForUpdate(
	        @Param("role") Role role);

}
