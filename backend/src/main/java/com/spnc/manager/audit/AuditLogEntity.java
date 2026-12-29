package com.spnc.manager.audit;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("t_sys_audit_log")
public class AuditLogEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private String requestId;

	private Long actorUserId;

	private Long companyId;

	private String action;

	private String resourceType;

	private Long resourceId;

	private String result;

	private LocalDateTime occurredAt;

	private String clientIp;

	private String userAgent;

	private String beforeSummary;

	private String afterSummary;

	private String errorCode;

}
