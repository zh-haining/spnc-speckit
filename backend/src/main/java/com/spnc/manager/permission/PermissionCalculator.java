package com.spnc.manager.permission;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.Set;

@Service
public class PermissionCalculator {

	private final UserRoleMapper userRoles;

	private final RoleMenuPermissionMapper permissions;

	private final RoleMapper roles;

	private final MenuMapper menus;

	public PermissionCalculator(UserRoleMapper userRoles, RoleMenuPermissionMapper permissions,
			RoleMapper roles, MenuMapper menus) {
		this.userRoles = userRoles;
		this.permissions = permissions;
		this.roles = roles;
		this.menus = menus;
	}

	public Set<String> calculate(Long userId, Long companyId) {
		Set<String> result = new HashSet<>();
		var roleLinks = userRoles.selectList(new LambdaQueryWrapper<UserRoleEntity>()
			.eq(UserRoleEntity::getUserId, userId).eq(UserRoleEntity::getCompanyId, companyId)
			.isNull(UserRoleEntity::getDeletedAt));
		for (var link : roleLinks) {
			var role = roles.selectOne(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getId, link.getRoleId())
				.eq(RoleEntity::getCompanyId, companyId).eq(RoleEntity::getStatus, "ENABLED")
				.isNull(RoleEntity::getDeletedAt));
			if (role == null)
				continue;
			var entries = permissions.selectList(new LambdaQueryWrapper<RoleMenuPermissionEntity>()
				.eq(RoleMenuPermissionEntity::getRoleId, role.getId())
				.eq(RoleMenuPermissionEntity::getCompanyId, companyId));
			for (var entry : entries) {
				var menu = menus.selectOne(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getId, entry.getMenuId())
					.eq(MenuEntity::getCompanyId, companyId).eq(MenuEntity::getStatus, "ENABLED")
					.isNull(MenuEntity::getDeletedAt));
				if (menu == null)
					continue;
				add(result, menu.getCode(), "query", entry.getQueryAllowed());
				add(result, menu.getCode(), "create", entry.getCreateAllowed());
				add(result, menu.getCode(), "update", entry.getUpdateAllowed());
				add(result, menu.getCode(), "delete", entry.getDeleteAllowed());
			}
		}
		return result;
	}

	private void add(Set<String> result, String code, String operation, Boolean allowed) {
		if (Boolean.TRUE.equals(allowed))
			result.add(code + ":" + operation);
	}

}
