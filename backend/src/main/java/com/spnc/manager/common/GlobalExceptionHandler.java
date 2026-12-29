package com.spnc.manager.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(BusinessException.class)
	ResponseEntity<Map<String, Object>> business(BusinessException ex, HttpServletRequest req) {
		return ResponseEntity.status(ex.getStatus())
			.body(Map.of("requestId", requestId(req), "code", ex.getCode().name(), "message", ex.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<Map<String, Object>> unexpected(Exception ex, HttpServletRequest req) {
		log.error("请求处理失败，requestId={}", requestId(req), ex);
		return ResponseEntity.internalServerError()
			.body(Map.of("requestId", requestId(req), "code", ErrorCode.INTERNAL_ERROR.name(), "message", "请求处理失败"));
	}

	private String requestId(HttpServletRequest req) {
		Object id = req.getAttribute(RequestIdFilter.ATTRIBUTE);
		return id == null ? "unknown" : id.toString();
	}

}
