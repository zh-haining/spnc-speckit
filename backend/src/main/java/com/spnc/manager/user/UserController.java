package com.spnc.manager.user;

import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.AccessControlService;
import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.CrudOperation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserManagementService service;

	private final AccessControlService access;

	public UserController(UserManagementService service, AccessControlService access) {
		this.service = service;
		this.access = access;
	}

	@GetMapping
	public ApiResponse<?> list() {
		long companyId = CompanyContext.getRequired();
		access.requireCompanyPermission(companyId, "organization-users", CrudOperation.QUERY);
		return ApiResponse.of("request-context", service.listByCompany(companyId).stream().map(UserView::from).toList());
	}

	@GetMapping("/company-admins")
	public ApiResponse<?> admins() {
		access.requirePlatformAdmin();
		return ApiResponse.of("request-context", service.listCompanyAdmins().stream().map(UserView::from).toList());
	}

	@PostMapping("/company-admins")
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<?> createAdmin(@Valid @RequestBody UserEntity body) {
		access.requirePlatformAdmin();
		if (body.getCompanyId() == null)
			throw new IllegalArgumentException("公司管理员必须归属公司");
		return ApiResponse.of("request-context", UserView.from(service.create(body, body.getCompanyId(), true)));
	}

	@PutMapping("/company-admins/{id}")
	public ApiResponse<?> updateAdmin(@PathVariable long id, @Valid @RequestBody UserEntity body) {
		access.requirePlatformAdmin();
		return ApiResponse.of("request-context", UserView.from(service.updateCompanyAdmin(id, body)));
	}

	@DeleteMapping("/company-admins/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void disableAdmin(@PathVariable long id) {
		access.requirePlatformAdmin();
		service.logicalDeleteCompanyAdmin(id);
	}

	@PostMapping("/company-admins/{id}/restore")
	public ApiResponse<?> restoreAdmin(@PathVariable long id) {
		access.requirePlatformAdmin();
		return ApiResponse.of("request-context", UserView.from(service.restoreCompanyAdmin(id)));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<?> create(@Valid @RequestBody UserEntity body) {
		long companyId = CompanyContext.getRequired();
		access.requireCompanyPermission(companyId, "organization-users", CrudOperation.CREATE);
		return ApiResponse.of("request-context", UserView.from(service.create(body, companyId, false)));
	}

	@PutMapping("/{id}")
	public ApiResponse<?> update(@PathVariable long id, @Valid @RequestBody UserEntity body) {
		long companyId = CompanyContext.getRequired();
		access.requireCompanyPermission(companyId, "organization-users", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", UserView.from(service.update(id, body, companyId)));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void disable(@PathVariable long id) {
		long companyId = CompanyContext.getRequired();
		access.requireCompanyPermission(companyId, "organization-users", CrudOperation.DELETE);
		service.logicalDelete(id, companyId);
	}

	@PostMapping("/{id}/restore")
	public ApiResponse<?> restore(@PathVariable long id) {
		long companyId = CompanyContext.getRequired();
		access.requireCompanyPermission(companyId, "organization-users", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", UserView.from(service.restore(id, companyId)));
	}

}
