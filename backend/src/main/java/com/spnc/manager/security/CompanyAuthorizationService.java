package com.spnc.manager.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.BusinessException;
import com.spnc.manager.common.ErrorCode;
import com.spnc.manager.company.CompanyEntity;
import com.spnc.manager.company.CompanyMapper;
import com.spnc.manager.user.UserEntity;
import com.spnc.manager.user.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CompanyAuthorizationService {

	private final CompanyMapper companies;

	private final UserMapper users;

	public CompanyAuthorizationService(CompanyMapper companies, UserMapper users) {
		this.companies = companies;
		this.users = users;
	}

	public void requireCompanyUser(Long userId, Long companyId) {
		UserEntity user = users.selectById(userId);
		CompanyEntity company = companies.selectById(companyId);
		if (user == null || user.getDeletedAt() != null || !"ENABLED".equals(user.getStatus())
				|| user.getCompanyId() == null || !user.getCompanyId().equals(companyId)
				|| company == null || company.getDeletedAt() != null || !"ENABLED".equals(company.getStatus()))
			throw denied();
	}

	public long userSessionVersion(Long userId) {
		UserEntity user = users.selectById(userId);
		if (user == null || user.getSessionVersion() == null)
			throw denied();
		return user.getSessionVersion();
	}

	private BusinessException denied() {
		return new BusinessException(ErrorCode.AUTH_COMPANY_ACCESS_DENIED, HttpStatus.FORBIDDEN, "无权访问当前公司");
	}

}
