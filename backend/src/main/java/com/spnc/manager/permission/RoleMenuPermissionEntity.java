package com.spnc.manager.permission;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("t_sys_role_menu_permission")
public class RoleMenuPermissionEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long companyId;

	private Long roleId;

	private Long menuId;

	private Boolean queryAllowed;

	private Boolean createAllowed;

	private Boolean updateAllowed;

	private Boolean deleteAllowed;

}
