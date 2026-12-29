package com.spnc.manager.company;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_company")
public class CompanyEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private String code;

	private String name;

	private String status;

	private LocalDateTime deletedAt;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
