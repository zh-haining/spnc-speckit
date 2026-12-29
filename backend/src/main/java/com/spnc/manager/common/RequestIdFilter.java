package com.spnc.manager.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.UUID;

public class RequestIdFilter extends OncePerRequestFilter {

	public static final String ATTRIBUTE = "spnc.requestId";

	@Override
	protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
			throws ServletException, IOException {
		String id = req.getHeader("X-Request-Id");
		if (id == null || id.isBlank() || id.length() > 128)
			id = UUID.randomUUID().toString();
		req.setAttribute(ATTRIBUTE, id);
		res.setHeader("X-Request-Id", id);
		chain.doFilter(req, res);
	}

}
