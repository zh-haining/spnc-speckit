package com.spnc.manager.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_user")
public class UserEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private String username;

	private String phone;

	private String passwordHash;

	private String status;

	private Boolean platformAdmin;

	private Long companyId;

	private Boolean companyAdmin;

	private Long sessionVersion;

	private LocalDateTime deletedAt;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
