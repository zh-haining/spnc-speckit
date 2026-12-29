package com.spnc.manager.organization;

import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.AccessControlService;
import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.CrudOperation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organization")
public class OrganizationController {

	private final OrganizationService service;

	private final AccessControlService access;

	public OrganizationController(OrganizationService service, AccessControlService access) {
		this.service = service;
		this.access = access;
	}

	private long company() {
		return CompanyContext.getRequired();
	}

	@GetMapping("/departments")
	public ApiResponse<?> departments() {
		access.requireCompanyPermission(company(), "organization-departments", CrudOperation.QUERY);
		return ApiResponse.of("request-context", service.departments(company()));
	}

	@PostMapping("/departments")
	public ApiResponse<?> createDepartment(@Valid @RequestBody DepartmentEntity b) {
		access.requireCompanyPermission(company(), "organization-departments", CrudOperation.CREATE);
		return ApiResponse.of("request-context", service.createDepartment(b, company()));
	}

	@PutMapping("/departments/{id}")
	public ApiResponse<?> updateDepartment(@PathVariable long id, @Valid @RequestBody DepartmentEntity b) {
		access.requireCompanyPermission(company(), "organization-departments", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.updateDepartment(id, company(), b));
	}

	@DeleteMapping("/departments/{id}")
	public void deleteDepartment(@PathVariable long id) {
		access.requireCompanyPermission(company(), "organization-departments", CrudOperation.DELETE);
		service.deleteDepartment(id, company());
	}

	@PostMapping("/departments/{id}/restore")
	public ApiResponse<?> restoreDepartment(@PathVariable long id) {
		access.requireCompanyPermission(company(), "organization-departments", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.restoreDepartment(id, company()));
	}

	@GetMapping("/positions")
	public ApiResponse<?> positions() {
		access.requireCompanyPermission(company(), "organization-positions", CrudOperation.QUERY);
		return ApiResponse.of("request-context", service.positions(company()));
	}

	@PostMapping("/positions")
	public ApiResponse<?> createPosition(@Valid @RequestBody PositionEntity b) {
		access.requireCompanyPermission(company(), "organization-positions", CrudOperation.CREATE);
		return ApiResponse.of("request-context", service.createPosition(b, company()));
	}

	@PutMapping("/positions/{id}")
	public ApiResponse<?> updatePosition(@PathVariable long id, @Valid @RequestBody PositionEntity b) {
		access.requireCompanyPermission(company(), "organization-positions", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.updatePosition(id, company(), b));
	}

	@DeleteMapping("/positions/{id}")
	public void deletePosition(@PathVariable long id) {
		access.requireCompanyPermission(company(), "organization-positions", CrudOperation.DELETE);
		service.deletePosition(id, company());
	}

	@PostMapping("/positions/{id}/restore")
	public ApiResponse<?> restorePosition(@PathVariable long id) {
		access.requireCompanyPermission(company(), "organization-positions", CrudOperation.UPDATE);
		return ApiResponse.of("request-context", service.restorePosition(id, company()));
	}

}
