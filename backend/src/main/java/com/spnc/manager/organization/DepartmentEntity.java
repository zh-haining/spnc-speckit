package com.spnc.manager.organization;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_department")
public class DepartmentEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long companyId;

	private Long parentId;

	private String code;

	private String name;

	private Integer sort;

	private String status;

	private LocalDateTime deletedAt;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
