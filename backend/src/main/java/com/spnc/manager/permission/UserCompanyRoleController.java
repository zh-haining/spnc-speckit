package com.spnc.manager.permission;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.common.BusinessException;
import com.spnc.manager.common.ErrorCode;
import com.spnc.manager.security.AccessControlService;
import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.CrudOperation;
import com.spnc.manager.user.UserEntity;
import com.spnc.manager.user.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/permissions/user-roles")
public class UserCompanyRoleController {

	private final UserRoleMapper mapper;

	private final AccessControlService access;

	private final UserMapper users;

	private final RoleMapper roles;

	public UserCompanyRoleController(UserRoleMapper mapper, AccessControlService access, UserMapper users,
			RoleMapper roles) {
		this.mapper = mapper;
		this.access = access;
		this.users = users;
		this.roles = roles;
	}

	private long c() {
		return CompanyContext.getRequired();
	}

	@GetMapping("/{userId}")
	public ApiResponse<?> list(@PathVariable long userId) {
		access.requireCompanyPermission(c(), "permission-user-roles", CrudOperation.QUERY);
		ensureUser(userId);
		return ApiResponse.of("request-context", mapper.selectList(new LambdaQueryWrapper<UserRoleEntity>()
			.eq(UserRoleEntity::getCompanyId, c()).eq(UserRoleEntity::getUserId, userId)
			.isNull(UserRoleEntity::getDeletedAt)));
	}

	@PostMapping("/{userId}/{roleId}")
	public ApiResponse<?> add(@PathVariable long userId, @PathVariable long roleId) {
		access.requireCompanyPermission(c(), "permission-user-roles", CrudOperation.UPDATE);
		ensureUser(userId);
		var role = roles.selectOne(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getId, roleId)
			.eq(RoleEntity::getCompanyId, c()).eq(RoleEntity::getStatus, "ENABLED")
			.isNull(RoleEntity::getDeletedAt));
		if (role == null)
			throw conflict("角色不存在、跨公司或未启用");
		var duplicate = mapper.selectOne(new LambdaQueryWrapper<UserRoleEntity>()
			.eq(UserRoleEntity::getCompanyId, c()).eq(UserRoleEntity::getUserId, userId)
			.eq(UserRoleEntity::getRoleId, roleId).isNull(UserRoleEntity::getDeletedAt));
		if (duplicate != null)
			throw conflict("角色已分配");
		var link = new UserRoleEntity();
		link.setCompanyId(c());
		link.setUserId(userId);
		link.setRoleId(roleId);
		mapper.insert(link);
		return ApiResponse.of("request-context", link);
	}

	@DeleteMapping("/{userId}/{roleId}")
	public void remove(@PathVariable long userId, @PathVariable long roleId) {
		access.requireCompanyPermission(c(), "permission-user-roles", CrudOperation.UPDATE);
		var link = mapper.selectOne(new LambdaQueryWrapper<UserRoleEntity>()
			.eq(UserRoleEntity::getCompanyId, c()).eq(UserRoleEntity::getUserId, userId)
			.eq(UserRoleEntity::getRoleId, roleId).isNull(UserRoleEntity::getDeletedAt));
		if (link != null) {
			link.setDeletedAt(LocalDateTime.now());
			mapper.updateById(link);
		}
	}

	private void ensureUser(long userId) {
		var user = users.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getId, userId)
			.eq(UserEntity::getCompanyId, c()).isNull(UserEntity::getDeletedAt));
		if (user == null)
			throw conflict("用户不存在、跨公司或已删除");
	}

	private BusinessException conflict(String message) {
		return new BusinessException(ErrorCode.RESOURCE_CONFLICT, HttpStatus.CONFLICT, message);
	}

}
