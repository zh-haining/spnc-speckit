package com.spnc.manager.security;

import com.spnc.manager.common.BusinessException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class CompanyContextFilter extends OncePerRequestFilter {

	public static final String SESSION_COMPANY_ID = "spnc.currentCompanyId";

	public static final String SESSION_USER_VERSION = "spnc.userSessionVersion";

	private final CompanyAuthorizationService authorizationService;

	public CompanyContextFilter(CompanyAuthorizationService authorizationService) {
		this.authorizationService = authorizationService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
			throws ServletException, IOException {
		try {
			var auth = SecurityContextHolder.getContext().getAuthentication();
			var session = req.getSession(false);
			Object rawCompany = session == null ? null : session.getAttribute(SESSION_COMPANY_ID);
			Long companyId = companyId(rawCompany);
			if (auth != null && auth.getPrincipal() instanceof SpncPrincipal principal && !principal.platformAdmin()) {
				try {
					if (companyId == null || principal.companyId() == null || !principal.companyId().equals(companyId)
							|| authorizationService.userSessionVersion(principal.userId()) != number(session.getAttribute(SESSION_USER_VERSION))) {
						reject(res, session);
						return;
					}
					CompanyContext.set(companyId);
				}
				catch (BusinessException ex) {
					reject(res, session);
					return;
				}
			}
			chain.doFilter(req, res);
		}
		finally {
			CompanyContext.clear();
		}
	}

	private Long companyId(Object value) {
		if (value instanceof Number number)
			return number.longValue();
		if (value instanceof String text) {
			try {
				return Long.valueOf(text);
			}
			catch (NumberFormatException ignored) {
				return null;
			}
		}
		return null;
	}

	private long number(Object value) {
		return value instanceof Number n ? n.longValue() : -1L;
	}

	private void reject(HttpServletResponse response, jakarta.servlet.http.HttpSession session) throws IOException {
		CompanyContext.clear();
		if (session != null)
			session.removeAttribute(SESSION_COMPANY_ID);
		response.sendError(HttpServletResponse.SC_FORBIDDEN, "公司上下文已失效");
	}

}
