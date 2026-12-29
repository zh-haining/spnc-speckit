package com.spnc.manager.company;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.*;
import com.spnc.manager.permission.MenuEntity;
import com.spnc.manager.permission.MenuMapper;
import com.spnc.manager.security.SessionInvalidationService;
import com.spnc.manager.user.UserEntity;
import com.spnc.manager.user.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompanyManagementService {

	private final CompanyMapper mapper;

	private final com.spnc.manager.security.SessionInvalidationService sessions;

	private final MenuMapper menus;

	public CompanyManagementService(CompanyMapper mapper, com.spnc.manager.security.SessionInvalidationService sessions,
			MenuMapper menus) {
		this.mapper = mapper;
		this.sessions = sessions;
		this.menus = menus;
	}

	public List<CompanyEntity> list() {
		return mapper.selectList(new LambdaQueryWrapper<CompanyEntity>().isNull(CompanyEntity::getDeletedAt)
			.orderByAsc(CompanyEntity::getName));
	}

	private void initializeMenus(long companyId) {
		var organization = menu(companyId, null, "organization", "组织管理", "DIRECTORY", null, 10);
		var permission = menu(companyId, null, "permission", "权限管理", "DIRECTORY", null, 20);
		menu(companyId, null, "audit", "审计日志", "PAGE", "/audit-logs", 30);
		menu(companyId, organization.getId(), "organization-users", "用户管理", "PAGE", "/organization/users", 5);
		menu(companyId, organization.getId(), "organization-departments", "部门管理", "PAGE", "/organization/departments", 10);
		menu(companyId, organization.getId(), "organization-positions", "岗位管理", "PAGE", "/organization/positions", 20);
		menu(companyId, permission.getId(), "permission-menus", "菜单管理", "PAGE", "/permission/menus", 10);
		menu(companyId, permission.getId(), "permission-roles", "角色管理", "PAGE", "/permission/roles", 20);
		menu(companyId, permission.getId(), "permission-user-roles", "用户角色", "PAGE", "/permission/user-roles", 30);
	}

	private MenuEntity menu(long companyId, Long parentId, String code, String name, String type, String route, int sort) {
		var item = new MenuEntity();
		item.setCompanyId(companyId);
		item.setParentId(parentId);
		item.setCode(code);
		item.setName(name);
		item.setType(type);
		item.setRoute(route);
		item.setSort(sort);
		item.setStatus("ENABLED");
		menus.insert(item);
		return item;
	}

	public CompanyEntity get(long id) {
		var x = mapper.selectById(id);
		if (x == null || x.getDeletedAt() != null)
			throw error(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, "公司不存在");
		return x;
	}

	@Transactional
	public CompanyEntity create(CompanyEntity x) {
		x.setStatus("ENABLED");
		mapper.insert(x);
		initializeMenus(x.getId());
		return x;
	}

	@Transactional
	public CompanyEntity update(long id, CompanyEntity input) {
		var x = get(id);
		x.setCode(input.getCode());
		x.setName(input.getName());
		if (input.getStatus() != null)
			x.setStatus(input.getStatus());
		mapper.updateById(x);
		return x;
	}

	@Transactional
	public void disable(long id) {
		var x = get(id);
		x.setStatus("DISABLED");
		x.setDeletedAt(LocalDateTime.now());
		mapper.updateById(x);
		sessions.invalidateCompany(id);
	}

	@Transactional
	public CompanyEntity restore(long id) {
		var x = mapper.selectById(id);
		if (x == null)
			throw error(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, "公司不存在");
		x.setDeletedAt(null);
		x.setStatus("ENABLED");
		mapper.updateById(x);
		return x;
	}

	private BusinessException error(ErrorCode c, HttpStatus s, String m) {
		return new BusinessException(c, s, m);
	}

}
