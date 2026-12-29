package com.spnc.manager.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.*;
import com.spnc.manager.company.CompanyEntity;
import com.spnc.manager.company.CompanyMapper;
import com.spnc.manager.security.CompanyContextFilter;
import com.spnc.manager.security.SessionInvalidationService;
import com.spnc.manager.security.SpncPrincipal;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

	private final UserMapper users;

	private final CompanyMapper companies;

	private final PasswordEncoder encoder;

	private final SessionInvalidationService invalidation;

	public AuthService(UserMapper users, CompanyMapper companies, PasswordEncoder encoder,
			SessionInvalidationService invalidation) {
		this.users = users;
		this.companies = companies;
		this.encoder = encoder;
		this.invalidation = invalidation;
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> accountCompanies(String account) {
		var usersForAccount = users.selectList(new LambdaQueryWrapper<UserEntity>()
			.and(w -> w.eq(UserEntity::getUsername, account).or().eq(UserEntity::getPhone, account))
			.eq(UserEntity::getPlatformAdmin, false).eq(UserEntity::getStatus, "ENABLED")
			.isNull(UserEntity::getDeletedAt));
		return usersForAccount.stream().map(UserEntity::getCompanyId).filter(java.util.Objects::nonNull).distinct()
			.map(companyId -> companies.selectOne(new LambdaQueryWrapper<CompanyEntity>().eq(CompanyEntity::getId, companyId)
				.eq(CompanyEntity::getStatus, "ENABLED").isNull(CompanyEntity::getDeletedAt)))
			.filter(java.util.Objects::nonNull)
			.map(company -> Map.<String, Object>of("id", company.getId(), "name", company.getName(), "code", company.getCode()))
			.toList();
	}

	@Transactional(readOnly = true)
	public boolean accountIsPlatformAdmin(String account) {
		return users.selectOne(new LambdaQueryWrapper<UserEntity>()
			.and(w -> w.eq(UserEntity::getUsername, account).or().eq(UserEntity::getPhone, account))
			.eq(UserEntity::getPlatformAdmin, true).eq(UserEntity::getStatus, "ENABLED")
			.isNull(UserEntity::getCompanyId).isNull(UserEntity::getDeletedAt)) != null;
	}

	@Transactional(readOnly = true)
	public UserEntity authenticate(String companyCode, String account, String password) {
		LambdaQueryWrapper<UserEntity> query = new LambdaQueryWrapper<UserEntity>()
			.and(w -> w.eq(UserEntity::getUsername, account).or().eq(UserEntity::getPhone, account))
			.isNull(UserEntity::getDeletedAt).eq(UserEntity::getStatus, "ENABLED");
		if (companyCode == null || companyCode.isBlank()) {
			query.eq(UserEntity::getPlatformAdmin, true).isNull(UserEntity::getCompanyId);
		}
		else {
			var company = companies.selectOne(new LambdaQueryWrapper<CompanyEntity>().eq(CompanyEntity::getCode, companyCode)
				.eq(CompanyEntity::getStatus, "ENABLED").isNull(CompanyEntity::getDeletedAt));
			if (company == null)
				throw invalidCredentials();
			query.eq(UserEntity::getCompanyId, company.getId()).eq(UserEntity::getPlatformAdmin, false);
		}
		UserEntity user = users.selectOne(query);
		if (user == null || !encoder.matches(password, user.getPasswordHash()))
			throw invalidCredentials();
		return user;
	}

	private BusinessException invalidCredentials() {
		return new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, HttpStatus.UNAUTHORIZED, "账号或密码错误");
	}

	@Transactional(readOnly = true)
	public UserEntity authenticatePrincipal(Long userId) {
		var user = users.selectById(userId);
		if (user == null || user.getDeletedAt() != null || !"ENABLED".equals(user.getStatus()))
			throw new BusinessException(ErrorCode.AUTH_REQUIRED, HttpStatus.UNAUTHORIZED, "会话已失效");
		return user;
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> companies(Long userId) {
		var user = users.selectById(userId);
		if (user == null || Boolean.TRUE.equals(user.getPlatformAdmin()) || user.getCompanyId() == null)
			return List.of();
		var company = companies.selectOne(new LambdaQueryWrapper<CompanyEntity>().eq(CompanyEntity::getId, user.getCompanyId())
			.eq(CompanyEntity::getStatus, "ENABLED").isNull(CompanyEntity::getDeletedAt));
		if (company == null)
			return List.of();
		return List.of(Map.of("id", company.getId(), "name", company.getName(), "code", company.getCode(),
			"isCompanyAdmin", Boolean.TRUE.equals(user.getCompanyAdmin())));
	}

	public void establish(UserEntity user, Long companyId, HttpSession session) {
		if (companyId == null || Boolean.TRUE.equals(user.getPlatformAdmin()) || user.getCompanyId() == null
				|| !companyId.equals(user.getCompanyId()))
			throw new BusinessException(ErrorCode.AUTH_COMPANY_ACCESS_DENIED, HttpStatus.FORBIDDEN, "无权访问当前公司");
		var company = companies.selectOne(new LambdaQueryWrapper<CompanyEntity>().eq(CompanyEntity::getId, companyId)
			.eq(CompanyEntity::getStatus, "ENABLED").isNull(CompanyEntity::getDeletedAt));
		if (company == null)
			throw new BusinessException(ErrorCode.AUTH_COMPANY_ACCESS_DENIED, HttpStatus.FORBIDDEN, "无权访问当前公司");
		session.setAttribute(CompanyContextFilter.SESSION_COMPANY_ID, companyId);
	}

	public void loginSession(UserEntity user, HttpSession session) {
		var auth = new UsernamePasswordAuthenticationToken(
				new SpncPrincipal(user.getId(), user.getUsername(), Boolean.TRUE.equals(user.getPlatformAdmin()),
					Boolean.TRUE.equals(user.getCompanyAdmin()), user.getCompanyId()), null, List.of());
		SecurityContextHolder.getContext().setAuthentication(auth);
		session.setAttribute("spnc.userId", user.getId());
		invalidation.register(user.getId(), session.getId());
		session.setAttribute(CompanyContextFilter.SESSION_USER_VERSION,
				user.getSessionVersion() == null ? 0L : user.getSessionVersion());
	}

}
