package com.spnc.manager.permission;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_role")
public class RoleEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long companyId;

	private String code;

	private String name;

	private String description;

	private String status;

	private LocalDateTime deletedAt;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
