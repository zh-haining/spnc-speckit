package com.spnc.manager.audit;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.ApiResponse;
import com.spnc.manager.security.AccessControlService;
import com.spnc.manager.security.CompanyContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditController {

	private final AuditLogMapper mapper;

	private final AccessControlService access;

	public AuditController(AuditLogMapper mapper, AccessControlService access) {
		this.mapper = mapper;
		this.access = access;
	}

	@GetMapping
	public ApiResponse<?> list(@RequestParam(required = false) String action,
			@RequestParam(required = false) Long actorUserId) {
		var query = new LambdaQueryWrapper<AuditLogEntity>().eq(action != null, AuditLogEntity::getAction, action)
			.eq(actorUserId != null, AuditLogEntity::getActorUserId, actorUserId)
			.orderByDesc(AuditLogEntity::getOccurredAt);
		if (!access.principal().platformAdmin()) {
			query.eq(AuditLogEntity::getCompanyId, CompanyContext.getRequired());
		}
		return ApiResponse.of("request-context", mapper.selectList(query));
	}

}
