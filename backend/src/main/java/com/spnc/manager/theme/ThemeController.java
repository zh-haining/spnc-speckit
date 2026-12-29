package com.spnc.manager.theme;

import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.SpncPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/theme")
public class ThemeController {

	private final ThemeService service;

	public ThemeController(ThemeService service) {
		this.service = service;
	}

	private SpncPrincipal principal() {
		return (SpncPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
	}

	@GetMapping
	public ApiResponse<?> get() {
		var p = principal();
		return ApiResponse.of("request-context", service.get(p.userId(), CompanyContext.getRequired()));
	}

	record Request(String theme) {
	}

	@PutMapping
	public ApiResponse<?> set(@RequestBody Request r) {
		var p = principal();
		return ApiResponse.of("request-context", service.set(p.userId(), CompanyContext.getRequired(), r.theme()));
	}

}
