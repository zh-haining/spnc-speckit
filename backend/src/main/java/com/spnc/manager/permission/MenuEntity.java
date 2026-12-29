package com.spnc.manager.permission;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_menu")
public class MenuEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long companyId;

	private Long parentId;

	private String code;

	private String name;

	private String type;

	private String route;

	private String component;

	private Integer sort;

	private String status;

	private LocalDateTime deletedAt;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
