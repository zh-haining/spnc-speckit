package com.spnc.manager.organization;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.common.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganizationService {

	private final DepartmentMapper departments;

	private final PositionMapper positions;

	public OrganizationService(DepartmentMapper departments, PositionMapper positions) {
		this.departments = departments;
		this.positions = positions;
	}

	public List<DepartmentEntity> departments(long companyId) {
		return departments
			.selectList(new LambdaQueryWrapper<DepartmentEntity>().eq(DepartmentEntity::getCompanyId, companyId)
				.isNull(DepartmentEntity::getDeletedAt)
				.orderByAsc(DepartmentEntity::getSort));
	}

	@Transactional
	public DepartmentEntity createDepartment(DepartmentEntity e, long c) {
		e.setCompanyId(c);
		e.setStatus("ENABLED");
		validateParent(e.getParentId(), c);
		ensureDepartmentUnique(c, e.getCode(), e.getName(), null);
		departments.insert(e);
		return e;
	}

	@Transactional
	public DepartmentEntity updateDepartment(long id, long c, DepartmentEntity input) {
		var e = requireDepartment(id, c);
		validateParent(input.getParentId(), c);
		if (createsCycle(id, input.getParentId(), c))
			throw conflict("部门层级不能形成循环");
		ensureDepartmentUnique(c, input.getCode(), input.getName(), id);
		e.setParentId(input.getParentId());
		e.setCode(input.getCode());
		e.setName(input.getName());
		if (input.getStatus() != null)
			e.setStatus(input.getStatus());
		departments.updateById(e);
		return e;
	}

	@Transactional
	public void deleteDepartment(long id, long c) {
		var e = requireDepartment(id, c);
		e.setStatus("DISABLED");
		e.setDeletedAt(LocalDateTime.now());
		departments.updateById(e);
	}

	@Transactional
	public DepartmentEntity restoreDepartment(long id, long c) {
		var e = departments.selectById(id);
		if (e == null || !e.getCompanyId().equals(c))
			throw notFound();
		e.setDeletedAt(null);
		e.setStatus("ENABLED");
		departments.updateById(e);
		return e;
	}

	public List<PositionEntity> positions(long c) {
		return positions.selectList(new LambdaQueryWrapper<PositionEntity>().eq(PositionEntity::getCompanyId, c)
			.isNull(PositionEntity::getDeletedAt));
	}

	@Transactional
	public PositionEntity createPosition(PositionEntity e, long c) {
		e.setCompanyId(c);
		e.setStatus("ENABLED");
		ensurePositionUnique(c, e.getCode(), e.getName(), null);
		positions.insert(e);
		return e;
	}

	@Transactional
	public PositionEntity updatePosition(long id, long c, PositionEntity input) {
		var e = requirePosition(id, c);
		ensurePositionUnique(c, input.getCode(), input.getName(), id);
		e.setCode(input.getCode());
		e.setName(input.getName());
		if (input.getStatus() != null)
			e.setStatus(input.getStatus());
		positions.updateById(e);
		return e;
	}

	@Transactional
	public void deletePosition(long id, long c) {
		var e = requirePosition(id, c);
		e.setStatus("DISABLED");
		e.setDeletedAt(LocalDateTime.now());
		positions.updateById(e);
	}

	@Transactional
	public PositionEntity restorePosition(long id, long c) {
		var e = positions.selectById(id);
		if (e == null || !e.getCompanyId().equals(c))
			throw notFound();
		e.setDeletedAt(null);
		e.setStatus("ENABLED");
		positions.updateById(e);
		return e;
	}

	private void ensureDepartmentUnique(long c, String code, String name, Long id) {
		var q = new LambdaQueryWrapper<DepartmentEntity>().eq(DepartmentEntity::getCompanyId, c)
			.isNull(DepartmentEntity::getDeletedAt).and(w -> w.eq(DepartmentEntity::getCode, code).or().eq(DepartmentEntity::getName, name));
		if (id != null)
			q.ne(DepartmentEntity::getId, id);
		if (departments.selectCount(q) > 0)
			throw conflict("部门编码或名称已存在");
	}

	private void ensurePositionUnique(long c, String code, String name, Long id) {
		var q = new LambdaQueryWrapper<PositionEntity>().eq(PositionEntity::getCompanyId, c)
			.isNull(PositionEntity::getDeletedAt).and(w -> w.eq(PositionEntity::getCode, code).or().eq(PositionEntity::getName, name));
		if (id != null)
			q.ne(PositionEntity::getId, id);
		if (positions.selectCount(q) > 0)
			throw conflict("岗位编码或名称已存在");
	}

	private boolean createsCycle(long id, Long parentId, long companyId) {
		Long current = parentId;
		while (current != null) {
			if (current.equals(id))
				return true;
			var parent = departments.selectOne(new LambdaQueryWrapper<DepartmentEntity>().eq(DepartmentEntity::getId, current)
				.eq(DepartmentEntity::getCompanyId, companyId).isNull(DepartmentEntity::getDeletedAt));
			current = parent == null ? null : parent.getParentId();
		}
		return false;
	}

	private void validateParent(Long p, long c) {
		if (p != null && departments.selectOne(new LambdaQueryWrapper<DepartmentEntity>().eq(DepartmentEntity::getId, p)
			.eq(DepartmentEntity::getCompanyId, c)
			.eq(DepartmentEntity::getStatus, "ENABLED")
			.isNull(DepartmentEntity::getDeletedAt)) == null)
			throw conflict("上级部门不存在或未启用");
	}

	private DepartmentEntity requireDepartment(long id, long c) {
		var e = departments.selectOne(new LambdaQueryWrapper<DepartmentEntity>().eq(DepartmentEntity::getId, id)
			.eq(DepartmentEntity::getCompanyId, c)
			.isNull(DepartmentEntity::getDeletedAt));
		if (e == null)
			throw notFound();
		return e;
	}

	private PositionEntity requirePosition(long id, long c) {
		var e = positions.selectOne(new LambdaQueryWrapper<PositionEntity>().eq(PositionEntity::getId, id)
			.eq(PositionEntity::getCompanyId, c)
			.isNull(PositionEntity::getDeletedAt));
		if (e == null)
			throw notFound();
		return e;
	}

	private BusinessException conflict(String s) {
		return new BusinessException(ErrorCode.RESOURCE_CONFLICT, HttpStatus.CONFLICT, s);
	}

	private BusinessException notFound() {
		return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, "资源不存在");
	}

}
