package com.spnc.manager.permission;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_user_role")
public class UserRoleEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long companyId;

	private Long userId;

	private Long roleId;

	private LocalDateTime deletedAt;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
