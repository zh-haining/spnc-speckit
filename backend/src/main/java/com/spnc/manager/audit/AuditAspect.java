package com.spnc.manager.audit;

import java.time.Instant;

import com.spnc.manager.security.CompanyContext;
import com.spnc.manager.security.SpncPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {

	private final AuditService audit;

	private final HttpServletRequest request;

	public AuditAspect(AuditService audit, HttpServletRequest request) {
		this.audit = audit;
		this.request = request;
	}

	@Around("@within(org.springframework.web.bind.annotation.RestController) && execution(public * *(..))")
	public Object record(ProceedingJoinPoint point) throws Throwable {
		try {
			Object result = point.proceed();
			write(point, "SUCCESS", null);
			return result;
		}
		catch (Throwable ex) {
			write(point, "FAILURE", ex.getClass().getSimpleName());
			throw ex;
		}
	}

	private void write(ProceedingJoinPoint point, String result, String errorCode) {
		try {
			var authentication = SecurityContextHolder.getContext().getAuthentication();
			Long actor = authentication != null && authentication.getPrincipal() instanceof SpncPrincipal principal
					? principal.userId() : null;
			Long company = CompanyContext.get();
			String action = point.getSignature().getName();
			String resource = point.getTarget().getClass().getSimpleName();
			Object requestIdValue = request.getAttribute(com.spnc.manager.common.RequestIdFilter.ATTRIBUTE);
			String requestId = requestIdValue == null ? request.getHeader("X-Request-Id") : requestIdValue.toString();
			audit.record(new AuditEvent(actor, company, action, resource, null, result,
					requestId == null ? "unknown" : requestId, Instant.now()));
		}
		catch (RuntimeException ignored) {
			// 审计失败不能改变业务响应
		}
	}

}
