package com.spnc.manager.security;

import com.spnc.manager.common.BusinessException;
import com.spnc.manager.common.ErrorCode;
import com.spnc.manager.permission.PermissionCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AccessControlService {

	private final CompanyAuthorizationService companyAuthorization;

	private final PermissionCalculator permissionCalculator;

	public AccessControlService(CompanyAuthorizationService companyAuthorization,
			PermissionCalculator permissionCalculator) {
		this.companyAuthorization = companyAuthorization;
		this.permissionCalculator = permissionCalculator;
	}

	public SpncPrincipal principal() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !(authentication.getPrincipal() instanceof SpncPrincipal principal))
			throw denied();
		return principal;
	}

	public void requirePlatformAdmin() {
		if (!principal().platformAdmin())
			throw denied();
	}

	public void requireCompanyPermission(long companyId, String resource, CrudOperation operation) {
		SpncPrincipal principal = principal();
		if (principal.platformAdmin())
			throw denied();
		if (principal.companyId() == null || principal.companyId() != companyId)
			throw denied();
		if (principal.companyAdmin())
			return;
		String permission = resource + ":" + operation.name().toLowerCase();
		if (!permissionCalculator.calculate(principal.userId(), companyId).contains(permission))
			throw denied();
	}

	private BusinessException denied() {
		return new BusinessException(ErrorCode.PERMISSION_DENIED, HttpStatus.FORBIDDEN, "无操作权限");
	}

}
