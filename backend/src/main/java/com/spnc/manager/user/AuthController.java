package com.spnc.manager.user;

import com.spnc.manager.common.ApiResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService auth;

	public AuthController(AuthService auth) {
		this.auth = auth;
	}

	record LoginRequest(String companyCode, @NotBlank String account, @NotBlank @Size(min = 8) String password) {
	}

	@GetMapping("/account-companies")
	public ApiResponse<?> accountCompanies(@RequestParam String account) {
		if (auth.accountIsPlatformAdmin(account))
			return ApiResponse.of(requestId(), Map.of("platformAdmin", true, "companies", List.of()));
		return ApiResponse.of(requestId(), Map.of("platformAdmin", false, "companies", auth.accountCompanies(account)));
	}

	@PostMapping("/login")
	public ApiResponse<?> login(@Valid @RequestBody LoginRequest body, HttpSession session) {
		UserEntity user = auth.authenticate(body.companyCode(), body.account(), body.password());
		auth.loginSession(user, session);
		var list = auth.companies(user.getId());
		if (!Boolean.TRUE.equals(user.getPlatformAdmin()) && user.getCompanyId() != null)
			auth.establish(user, user.getCompanyId(), session);
		return ApiResponse.of(requestId(), Map.of("userId", user.getId(), "username", user.getUsername(),
				"platformAdmin", Boolean.TRUE.equals(user.getPlatformAdmin()), "companyAdmin",
				Boolean.TRUE.equals(user.getCompanyAdmin()), "companyId", user.getCompanyId() == null ? 0 : user.getCompanyId(),
				"companies", list, "companySelected",
				Boolean.TRUE.equals(user.getPlatformAdmin()) || (user.getCompanyId() != null && list.size() == 1)));
	}

	@GetMapping("/me")
	public ApiResponse<?> me() {
		var p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		if (!(p instanceof com.spnc.manager.security.SpncPrincipal sp))
			throw new org.springframework.security.access.AccessDeniedException("未认证");
		var user = auth.authenticatePrincipal(sp.userId());
		return ApiResponse.of(requestId(), Map.of("userId", user.getId(), "username", user.getUsername(),
				"platformAdmin", Boolean.TRUE.equals(user.getPlatformAdmin()), "companyAdmin",
				Boolean.TRUE.equals(user.getCompanyAdmin()), "companyId", user.getCompanyId() == null ? 0 : user.getCompanyId(),
				"companies", auth.companies(user.getId())));
	}

	@PostMapping("/refresh")
	public ResponseEntity<Void> refresh(HttpSession session) {
		if (session.getAttribute("spnc.userId") == null)
			return ResponseEntity.status(401).build();
		session.setMaxInactiveInterval(1800);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpSession session) {
		SecurityContextHolder.clearContext();
		session.invalidate();
		return ResponseEntity.noContent().build();
	}

	private String requestId() {
		return "request-context";
	}

}
