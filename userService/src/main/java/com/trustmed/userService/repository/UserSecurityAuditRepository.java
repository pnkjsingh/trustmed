package com.trustmed.userService.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import com.trustmed.userService.entity.UserSecurityAudit;

public interface UserSecurityAuditRepository extends Repository<UserSecurityAudit, Long> {

	UserSecurityAudit save(UserSecurityAudit audit);

	List<UserSecurityAudit> findByUserNameOrderByOccurredAtDescAuditIdDesc(String userName);

	long countByUserName(String userName);
}