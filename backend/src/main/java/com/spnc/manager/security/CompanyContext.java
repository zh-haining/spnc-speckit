package com.spnc.manager.security;

import com.spnc.manager.common.BusinessException;
import com.spnc.manager.common.ErrorCode;
import org.springframework.http.HttpStatus;

public final class CompanyContext {

	private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

	private CompanyContext() {
	}

	public static void set(Long companyId) {
		CURRENT.set(companyId);
	}

	public static Long getRequired() {
		Long id = CURRENT.get();
		if (id == null)
			throw new BusinessException(ErrorCode.AUTH_COMPANY_CONTEXT_REQUIRED, HttpStatus.FORBIDDEN, "公司上下文不存在");
		return id;
	}

	public static Long get() {
		return CURRENT.get();
	}

	public static void clear() {
		CURRENT.remove();
	}

}
