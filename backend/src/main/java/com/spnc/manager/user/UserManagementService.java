package com.spnc.manager.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.*;
import com.spnc.manager.company.CompanyEntity;
import com.spnc.manager.company.CompanyMapper;
import com.spnc.manager.security.SessionInvalidationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserManagementService {

	private final UserMapper mapper;

	private final PasswordEncoder encoder;

	private final SessionInvalidationService sessions;

	private final CompanyMapper companies;

	public UserManagementService(UserMapper mapper, PasswordEncoder encoder, SessionInvalidationService sessions,
			CompanyMapper companies) {
		this.mapper = mapper;
		this.encoder = encoder;
		this.sessions = sessions;
		this.companies = companies;
	}

	public List<UserEntity> listByCompany(long companyId) {
		return mapper.selectList(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getCompanyId, companyId)
			.isNull(UserEntity::getDeletedAt).orderByAsc(UserEntity::getUsername));
	}

	public List<UserEntity> listCompanyAdmins() {
		return mapper.selectList(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getCompanyAdmin, true)
			.eq(UserEntity::getPlatformAdmin, false).isNull(UserEntity::getDeletedAt)
			.orderByAsc(UserEntity::getUsername));
	}

	public UserEntity get(long id) {
		var x = mapper.selectById(id);
		if (x == null || x.getDeletedAt() != null)
			throw err(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, "用户不存在");
		return x;
	}

	@Transactional
	public UserEntity create(UserEntity x, long companyId, boolean companyAdmin) {
		if (x.getPasswordHash() == null || !validPassword(x.getPasswordHash()))
			throw err(ErrorCode.VALIDATION_FAILED, HttpStatus.BAD_REQUEST, "密码必须至少8位且包含字母和数字");
		x.setCompanyId(companyId);
		var company = companies.selectOne(new LambdaQueryWrapper<CompanyEntity>().eq(CompanyEntity::getId, companyId)
			.eq(CompanyEntity::getStatus, "ENABLED").isNull(CompanyEntity::getDeletedAt));
		if (company == null)
			throw err(ErrorCode.RESOURCE_CONFLICT, HttpStatus.CONFLICT, "公司不存在或未启用");
		x.setCompanyAdmin(companyAdmin);
		x.setPlatformAdmin(false);
		x.setPasswordHash(encoder.encode(x.getPasswordHash()));
		x.setStatus("ENABLED");
		x.setSessionVersion(0L);
		mapper.insert(x);
		return x;
	}

	@Transactional
	public UserEntity update(long id, UserEntity input, long companyId) {
		var x = get(id);
		if (!companyIdEquals(x, companyId) || Boolean.TRUE.equals(x.getPlatformAdmin()))
			throw err(ErrorCode.PERMISSION_DENIED, HttpStatus.FORBIDDEN, "不能修改其他公司的用户");
		return updateFields(x, input);
	}

	@Transactional
	public UserEntity updateCompanyAdmin(long id, UserEntity input) {
		var x = get(id);
		if (Boolean.TRUE.equals(x.getPlatformAdmin()) || x.getCompanyId() == null)
			throw err(ErrorCode.PERMISSION_DENIED, HttpStatus.FORBIDDEN, "不能修改平台管理员");
		return updateFields(x, input);
	}

	@Transactional
	public void setCompanyAdmin(long id, boolean companyAdmin) {
		var x = get(id);
		if (Boolean.TRUE.equals(x.getPlatformAdmin()) || x.getCompanyId() == null)
			throw err(ErrorCode.PERMISSION_DENIED, HttpStatus.FORBIDDEN, "不能修改平台管理员");
		x.setCompanyAdmin(companyAdmin);
		x.setSessionVersion(version(x) + 1);
		mapper.updateById(x);
		sessions.invalidateUser(id);
	}

	@Transactional
	public void logicalDelete(long id, long companyId) {
		var x = get(id);
		if (!companyIdEquals(x, companyId) || Boolean.TRUE.equals(x.getPlatformAdmin()))
			throw err(ErrorCode.PERMISSION_DENIED, HttpStatus.FORBIDDEN, "不能停用其他公司的用户");
		logicalDelete(x);
	}

	@Transactional
	public void logicalDeleteCompanyAdmin(long id) {
		var x = get(id);
		if (Boolean.TRUE.equals(x.getPlatformAdmin()))
			throw err(ErrorCode.PERMISSION_DENIED, HttpStatus.FORBIDDEN, "不能停用平台管理员");
		logicalDelete(x);
	}

	@Transactional
	public UserEntity restore(long id, long companyId) {
		var x = mapper.selectById(id);
		if (x == null || !companyIdEquals(x, companyId))
			throw err(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, "用户不存在");
		restore(x);
		return x;
	}

	@Transactional
	public UserEntity restoreCompanyAdmin(long id) {
		var x = mapper.selectById(id);
		if (x == null || x.getCompanyId() == null || Boolean.TRUE.equals(x.getPlatformAdmin()))
			throw err(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, "用户不存在");
		restore(x);
		return x;
	}

	private UserEntity updateFields(UserEntity x, UserEntity input) {
		x.setUsername(input.getUsername());
		x.setPhone(input.getPhone());
		if (input.getStatus() != null && !input.getStatus().equals(x.getStatus())) {
			x.setStatus(input.getStatus());
			x.setSessionVersion(version(x) + 1);
			sessions.invalidateUser(x.getId());
		}
		if (input.getPasswordHash() != null && !input.getPasswordHash().isBlank()) {
			if (!validPassword(input.getPasswordHash()))
				throw err(ErrorCode.VALIDATION_FAILED, HttpStatus.BAD_REQUEST, "密码必须至少8位且包含字母和数字");
			x.setPasswordHash(encoder.encode(input.getPasswordHash()));
			x.setSessionVersion(version(x) + 1);
			sessions.invalidateUser(x.getId());
		}
		mapper.updateById(x);
		return x;
	}

	private void logicalDelete(UserEntity x) {
		x.setStatus("DISABLED");
		x.setDeletedAt(LocalDateTime.now());
		x.setSessionVersion(version(x) + 1);
		mapper.updateById(x);
		sessions.invalidateUser(x.getId());
	}

	private void restore(UserEntity x) {
		x.setDeletedAt(null);
		x.setStatus("ENABLED");
		x.setSessionVersion(version(x) + 1);
		mapper.updateById(x);
	}

	private boolean companyIdEquals(UserEntity x, long companyId) {
		return x.getCompanyId() != null && x.getCompanyId() == companyId;
	}

	private long version(UserEntity x) {
		return x.getSessionVersion() == null ? 0 : x.getSessionVersion();
	}

	private boolean validPassword(String s) {
		return s.length() >= 8 && s.matches(".*[A-Za-z].*") && s.matches(".*\\d.*");
	}

	private BusinessException err(ErrorCode c, HttpStatus s, String m) {
		return new BusinessException(c, s, m);
	}

}
