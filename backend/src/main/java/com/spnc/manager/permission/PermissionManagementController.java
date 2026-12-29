package com.spnc.manager.permission;

import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/permissions/manage")
public class PermissionManagementController {

	private final PermissionManagementService service;

	private final AccessControlService access;

	public PermissionManagementController(PermissionManagementService service, AccessControlService access) {
		this.service = service;
		this.access = access;
	}

	private long c() {
		return CompanyContext.getRequired();
	}

	@PostMapping("/menus")
	public ApiResponse<?> createMenu(@Valid @RequestBody MenuEntity e) {
		access.requireCompanyPermission(c(), "permission-menus", CrudOperation.CREATE);
		return ApiResponse.of("request-context", service.createMenu(e, c()));
	}

	@PutMapping("/menus/{id}")
	public ApiResponse<?> updateMenu(@PathVariable long id, @RequestBody MenuEntity e) {
		access.requireCompanyPermission(c(), "permission-menus", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.updateMenu(id, c(), e));
	}

	@PostMapping("/menus/{id}/restore")
	public ApiResponse<?> restoreMenu(@PathVariable long id) {
		access.requireCompanyPermission(c(), "permission-menus", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.restoreMenu(id, c()));
	}

	@DeleteMapping("/menus/{id}")
	public void deleteMenu(@PathVariable long id) {
		access.requireCompanyPermission(c(), "permission-menus", CrudOperation.DELETE);
		service.deleteMenu(id, c());
	}

	@PostMapping("/roles")
	public ApiResponse<?> createRole(@RequestBody RoleEntity e) {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.CREATE);
		return ApiResponse.of("request-context", service.createRole(e, c()));
	}

	@PutMapping("/roles/{id}")
	public ApiResponse<?> updateRole(@PathVariable long id, @RequestBody RoleEntity e) {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.updateRole(id, c(), e));
	}

	@PostMapping("/roles/{id}/restore")
	public ApiResponse<?> restoreRole(@PathVariable long id) {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.restoreRole(id, c()));
	}

	@DeleteMapping("/roles/{id}")
	public void deleteRole(@PathVariable long id) {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.DELETE);
		service.deleteRole(id, c());
	}

	@GetMapping("/matrix/{roleId}")
	public ApiResponse<?> matrix(@PathVariable long roleId) {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.QUERY);
		return ApiResponse.of("request-context", service.matrix(roleId, c()));
	}

	@PostMapping("/matrix")
	public void matrix(@RequestBody RoleMenuPermissionEntity e) {
		access.requireCompanyPermission(c(), "permission-roles", CrudOperation.UPDATE);
		service.setPermission(e, c());
	}

}
