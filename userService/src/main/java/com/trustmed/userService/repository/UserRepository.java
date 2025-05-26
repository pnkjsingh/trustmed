package com.trustmed.userService.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;

@Repository
public interface UserRepository extends JpaRepository<User, String>{
	
	Optional<User> findByEmail(String email);
	
	List<User> findByActive(Active status);

}
