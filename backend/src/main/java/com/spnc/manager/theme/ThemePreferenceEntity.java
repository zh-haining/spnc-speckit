package com.spnc.manager.theme;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_sys_user_theme_preference")
public class ThemePreferenceEntity {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long userId;

	private Long companyId;

	private String themeCode;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
