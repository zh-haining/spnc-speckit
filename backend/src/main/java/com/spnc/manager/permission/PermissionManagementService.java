package com.spnc.manager.permission;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class PermissionManagementService {

	private final MenuMapper menus;

	private final RoleMapper roles;

	private final RoleMenuPermissionMapper matrix;

	private final UserCompanyRoleMapper userRoles;

	public PermissionManagementService(MenuMapper menus, RoleMapper roles, RoleMenuPermissionMapper matrix,
			UserCompanyRoleMapper userRoles) {
		this.menus = menus;
		this.roles = roles;
		this.matrix = matrix;
		this.userRoles = userRoles;
	}

	@Transactional
	public MenuEntity createMenu(MenuEntity e, long c) {
		e.setCompanyId(c);
		e.setStatus("ENABLED");
		menus.insert(e);
		return e;
	}

	@Transactional
	public MenuEntity updateMenu(long id, long c, MenuEntity input) {
		var e = menu(id, c);
		if (input.getParentId() != null && (input.getParentId().equals(id) || menu(input.getParentId(), c) == null))
			throw new BusinessException(ErrorCode.RESOURCE_CONFLICT, HttpStatus.CONFLICT, "上级菜单不存在或不属于当前公司");
		e.setName(input.getName());
		e.setParentId(input.getParentId());
		e.setRoute(input.getRoute());
		e.setSort(input.getSort());
		if (input.getStatus() != null)
			e.setStatus(input.getStatus());
		menus.updateById(e);
		return e;
	}

	@Transactional
	public void deleteMenu(long id, long c) {
		var e = menu(id, c);
		e.setStatus("DISABLED");
		e.setDeletedAt(LocalDateTime.now());
		menus.updateById(e);
		disableChildren(id, c);
	}

	@Transactional
	public RoleEntity createRole(RoleEntity e, long c) {
		e.setCompanyId(c);
		e.setStatus("ENABLED");
		roles.insert(e);
		return e;
	}

	@Transactional
	public RoleEntity updateRole(long id, long c, RoleEntity input) {
		var e = role(id, c);
		e.setName(input.getName());
		e.setDescription(input.getDescription());
		if (input.getStatus() != null)
			e.setStatus(input.getStatus());
		roles.updateById(e);
		return e;
	}

	@Transactional
	public void deleteRole(long id, long c) {
		var e = role(id, c);
		e.setStatus("DISABLED");
		e.setDeletedAt(LocalDateTime.now());
		roles.updateById(e);
	}

	@Transactional
	public MenuEntity restoreMenu(long id, long c) {
		var e = menus.selectOne(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getId, id).eq(MenuEntity::getCompanyId, c));
		if (e == null) throw notFound("菜单不存在");
		e.setDeletedAt(null);
		e.setStatus("ENABLED");
		menus.updateById(e);
		return e;
	}

	@Transactional
	public RoleEntity restoreRole(long id, long c) {
		var e = roles.selectOne(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getId, id).eq(RoleEntity::getCompanyId, c));
		if (e == null) throw notFound("角色不存在");
		e.setDeletedAt(null);
		e.setStatus("ENABLED");
		roles.updateById(e);
		return e;
	}

	public java.util.List<RoleMenuPermissionEntity> matrix(long roleId, long c) {
		role(roleId, c);
		return matrix.selectList(new LambdaQueryWrapper<RoleMenuPermissionEntity>().eq(RoleMenuPermissionEntity::getRoleId, roleId).eq(RoleMenuPermissionEntity::getCompanyId, c));
	}

	@Transactional
	public void setPermission(RoleMenuPermissionEntity e, long c) {
		if (role(e.getRoleId(), c) == null || menu(e.getMenuId(), c) == null)
			throw new BusinessException(ErrorCode.RESOURCE_CONFLICT, HttpStatus.CONFLICT, "角色或菜单不存在");
		e.setCompanyId(c);
		var old = matrix.selectOne(new LambdaQueryWrapper<RoleMenuPermissionEntity>()
			.eq(RoleMenuPermissionEntity::getRoleId, e.getRoleId())
			.eq(RoleMenuPermissionEntity::getMenuId, e.getMenuId()));
		if (old == null)
			matrix.insert(e);
		else {
			e.setId(old.getId());
			matrix.updateById(e);
		}
	}

	private void disableChildren(long parentId, long companyId) {
		var children = menus.selectList(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getCompanyId, companyId)
			.eq(MenuEntity::getParentId, parentId).isNull(MenuEntity::getDeletedAt));
		for (var child : children) {
			child.setStatus("DISABLED");
			menus.updateById(child);
			disableChildren(child.getId(), companyId);
		}
	}

	private BusinessException notFound(String message) {
		return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, message);
	}

	private MenuEntity menu(long id, long c) {
		return menus.selectOne(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getId, id)
			.eq(MenuEntity::getCompanyId, c)
			.isNull(MenuEntity::getDeletedAt));
	}

	private RoleEntity role(long id, long c) {
		return roles.selectOne(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getId, id)
			.eq(RoleEntity::getCompanyId, c)
			.isNull(RoleEntity::getDeletedAt));
	}

}
