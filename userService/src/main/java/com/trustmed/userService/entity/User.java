package com.trustmed.userService.entity;

import java.time.Instant;

import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
//import lombok.Getter;
import lombok.NoArgsConstructor;
//import lombok.Setter;

@Entity
//@Setter
//@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user")

@Data
public class User {

//	@Id
//	@Column(unique = true, nullable = false)
//	private String userName;
//	
//	@Column(nullable = false)
//	private String password;
//	
//	@Column(unique = true, nullable = false, updatable = false)
//	private String email;
//	
//	//Enum
//	@Enumerated(EnumType.STRING)
//	private Role role;
//	
//	//Enum
//	@Enumerated(EnumType.STRING)
//	private Active active;
//	
//	@Column(name = "created_at", updatable = false)
//	private Instant createdAt = Instant.now();
	
	@Id
    @Column(name = "user_name", nullable = false, unique = true, length = 50)
    private String userName;  // Primary Key

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = true, unique = true, length = 100, updatable = false)
    private String email;

    @Column(name = "full_name", nullable = true, length = 100)
    private String fullName;

    @Column(name = "phone_number", nullable = true, length = 15)
    private String phoneNumber;

//    @Column(name = "profile_picture", nullable = true, length = 255)
//    private String profilePicture;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "last_login", nullable = true)
    private Instant lastLogin;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "active", nullable = false, length = 20)
    private Active active;
	
}