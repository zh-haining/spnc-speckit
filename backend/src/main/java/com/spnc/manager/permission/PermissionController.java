package com.spnc.manager.permission;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.AccessControlService;
import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.CrudOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

	private final MenuMapper menus;

	private final RoleMapper roles;

	private final AccessControlService access;

	private final PermissionCalculator permissionCalculator;

	public PermissionController(MenuMapper menus, RoleMapper roles, AccessControlService access,
			PermissionCalculator permissionCalculator) {
		this.menus = menus;
		this.roles = roles;
		this.access = access;
		this.permissionCalculator = permissionCalculator;
	}

	private long c() {
		return CompanyContext.getRequired();
	}

	@GetMapping("/menus")
	public ApiResponse<?> menus() {
		access.requireCompanyPermission(c(), "permission-menus", CrudOperation.QUERY);
		return ApiResponse.of("request-context", menus.selectList(new LambdaQueryWrapper<MenuEntity>()
			.eq(MenuEntity::getCompanyId, c()).eq(MenuEntity::getStatus, "ENABLED")
			.isNull(MenuEntity::getDeletedAt)));
	}

	@GetMapping("/roles")
	public ApiResponse<?> roles() {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.QUERY);
		return ApiResponse.of("request-context", roles.selectList(new LambdaQueryWrapper<RoleEntity>()
			.eq(RoleEntity::getCompanyId, c()).eq(RoleEntity::getStatus, "ENABLED")
			.isNull(RoleEntity::getDeletedAt)));
	}

	@GetMapping("/all-menus")
	public ApiResponse<?> allMenus() {
		access.requireCompanyPermission(c(), "permission-menus", CrudOperation.QUERY);
		return ApiResponse.of("request-context", menus.selectList(new LambdaQueryWrapper<MenuEntity>()
			.eq(MenuEntity::getCompanyId, c()).isNull(MenuEntity::getDeletedAt)));
	}

	@GetMapping("/effective")
	public ApiResponse<?> effective() {
		var principal = access.principal();
		if (principal.platformAdmin())
			return ApiResponse.of("request-context", Map.of("menus", List.of(), "permissions", Set.of()));
		long companyId = c();
		var activeMenus = menus.selectList(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getCompanyId, companyId)
			.eq(MenuEntity::getStatus, "ENABLED").isNull(MenuEntity::getDeletedAt));
		var permissions = permissionCalculator.calculate(principal.userId(), companyId);
		if (principal.companyAdmin())
			permissions = new HashSet<>(Set.of("*"));
		final var effectivePermissions = permissions;
		var visibleIds = new HashSet<Long>();
		var visibleMenus = activeMenus.stream()
			.filter(menu -> effectivePermissions.contains("*") || effectivePermissions.stream()
				.anyMatch(permission -> permission.startsWith(menu.getCode() + ":")))
			.peek(menu -> visibleIds.add(menu.getId())).toList();
		var byId = activeMenus.stream().collect(java.util.stream.Collectors.toMap(MenuEntity::getId, item -> item));
		for (var menu : List.copyOf(visibleMenus)) {
			var parentId = menu.getParentId();
			while (parentId != null && visibleIds.add(parentId)) {
				var parent = byId.get(parentId);
				parentId = parent == null ? null : parent.getParentId();
			}
		}
		var resultMenus = activeMenus.stream().filter(menu -> visibleIds.contains(menu.getId())).toList();
		return ApiResponse.of("request-context", Map.of("menus", resultMenus, "permissions", permissions));
	}

}
