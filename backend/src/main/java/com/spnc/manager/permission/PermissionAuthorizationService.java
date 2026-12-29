package com.spnc.manager.permission;

import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.SpncPrincipal;
import org.springframework.stereotype.Service;

@Service
public class PermissionAuthorizationService {

	private final PermissionCalculator calculator;

	public PermissionAuthorizationService(PermissionCalculator calculator) {
		this.calculator = calculator;
	}

	public boolean allowed(SpncPrincipal principal, boolean companyAdmin, String permission) {
		if (principal.platformAdmin() || CompanyContext.get() == null)
			return false;
		return companyAdmin || calculator.calculate(principal.userId(), CompanyContext.get()).contains(permission);
	}

}
