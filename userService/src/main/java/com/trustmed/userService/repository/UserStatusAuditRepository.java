
package com.trustmed.userService.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import com.trustmed.userService.entity.UserStatusAudit;

public interface UserStatusAuditRepository extends Repository<UserStatusAudit, Long> {

	UserStatusAudit save(UserStatusAudit audit);

	List<UserStatusAudit> findByUserNameOrderByChangedAtDescAuditIdDesc(
			String userName);

	List<UserStatusAudit> findByChangedByOrderByChangedAtDescAuditIdDesc(
			String changedBy);

	long countByUserName(String userName);
}
