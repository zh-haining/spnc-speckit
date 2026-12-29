package com.spnc.manager.company;

import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.AccessControlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

	private final CompanyManagementService service;

	private final AccessControlService access;

	public CompanyController(CompanyManagementService service, AccessControlService access) {
		this.service = service;
		this.access = access;
	}

	private void platform() {
		access.requirePlatformAdmin();
	}

	@GetMapping
	public ApiResponse<?> list() {
		platform();
		return ApiResponse.of("request-context", service.list());
	}

	@GetMapping("/{id}")
	public ApiResponse<?> get(@PathVariable long id) {
		platform();
		return ApiResponse.of("request-context", service.get(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<?> create(@Valid @RequestBody CompanyEntity body) {
		platform();
		return ApiResponse.of("request-context", service.create(body));
	}

	@PutMapping("/{id}")
	public ApiResponse<?> update(@PathVariable long id, @Valid @RequestBody CompanyEntity body) {
		platform();
		return ApiResponse.of("request-context", service.update(id, body));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void disable(@PathVariable long id) {
		platform();
		service.disable(id);
	}

	@PostMapping("/{id}/restore")
	public ApiResponse<?> restore(@PathVariable long id) {
		platform();
		return ApiResponse.of("request-context", service.restore(id));
	}

}
