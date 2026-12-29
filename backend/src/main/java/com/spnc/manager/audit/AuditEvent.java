package com.spnc.manager.audit;

import java.time.Instant;

public record AuditEvent(Long actorUserId, Long companyId, String action, String resourceType, Long resourceId,
		String result, String requestId, Instant occurredAt) {
}
