package com.spnc.manager.permission;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_user_company_role")
public class UserCompanyRoleEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long companyId;

	private Long userCompanyId;

	private Long roleId;

	private LocalDateTime deletedAt;

}
