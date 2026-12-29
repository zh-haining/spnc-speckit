package com.spnc.manager.theme;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ThemeService {

	private final ThemePreferenceMapper mapper;

	public ThemeService(ThemePreferenceMapper mapper) {
		this.mapper = mapper;
	}

	public ThemePreferenceEntity get(long userId, long companyId) {
		var x = mapper
			.selectOne(new LambdaQueryWrapper<ThemePreferenceEntity>().eq(ThemePreferenceEntity::getUserId, userId)
				.eq(ThemePreferenceEntity::getCompanyId, companyId));
		if (x == null) {
			x = new ThemePreferenceEntity();
			x.setUserId(userId);
			x.setCompanyId(companyId);
			x.setThemeCode("light");
		}
		return x;
	}

	@Transactional
	public ThemePreferenceEntity set(long userId, long companyId, String code) {
		if (!"light".equals(code) && !"dark".equals(code))
			throw new BusinessException(ErrorCode.VALIDATION_FAILED, HttpStatus.BAD_REQUEST, "主题标识无效");
		var x = mapper
			.selectOne(new LambdaQueryWrapper<ThemePreferenceEntity>().eq(ThemePreferenceEntity::getUserId, userId)
				.eq(ThemePreferenceEntity::getCompanyId, companyId));
		if (x == null) {
			x = new ThemePreferenceEntity();
			x.setUserId(userId);
			x.setCompanyId(companyId);
			x.setThemeCode(code);
			mapper.insert(x);
		}
		else {
			x.setThemeCode(code);
			mapper.updateById(x);
		}
		return x;
	}

}
