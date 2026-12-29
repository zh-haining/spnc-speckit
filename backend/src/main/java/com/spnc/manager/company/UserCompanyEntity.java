package com.spnc.manager.company;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_user_company")
public class UserCompanyEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long userId;

	private Long companyId;

	private String status;

	private Boolean isCompanyAdmin;

	private Long departmentId;

	private Long positionId;

	private Long sessionVersion;

	private LocalDateTime deletedAt;

}
