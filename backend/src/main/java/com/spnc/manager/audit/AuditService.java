package com.spnc.manager.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class AuditService {

	private static final Logger log = LoggerFactory.getLogger(AuditService.class);

	private final AuditLogMapper mapper;

	public AuditService(AuditLogMapper mapper) {
		this.mapper = mapper;
	}

	public void record(AuditEvent event) {
		var row = new AuditLogEntity();
		row.setActorUserId(event.actorUserId());
		row.setCompanyId(event.companyId());
		row.setAction(event.action());
		row.setResourceType(event.resourceType());
		row.setResourceId(event.resourceId());
		row.setResult(event.result());
		row.setRequestId(event.requestId());
		row.setOccurredAt(LocalDateTime.now());
		mapper.insert(row);
		log.info(
				"audit actor={} company={} action={} resourceType={} resourceId={} result={} requestId={} occurredAt={}",
				event.actorUserId(), event.companyId(), event.action(), event.resourceType(), event.resourceId(),
				event.result(), event.requestId(), event.occurredAt());
	}

}
