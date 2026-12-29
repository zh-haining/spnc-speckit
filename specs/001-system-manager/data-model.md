# 数据模型：管理系统基础能力

## 设计原则

- 所有主键使用 `BIGINT`，所有时间使用 UTC `DATETIME(3)`。
- 业务表默认 `created_at`、`updated_at`、`created_by`、`updated_by`；核心对象使用 `deleted_at NULL` 记录逻辑删除时间，禁止物理删除。
- `status` 只表达 `ENABLED`/`DISABLED`；删除和停用不是同一语义。
- 用户是公司内主体：普通用户通过 `t_sys_user.company_id` 且只能归属一个公司；平台管理员 `company_id` 为空，不属于任何公司。
- 任何公司内查询都必须使用服务端建立的 `CompanyContext`，不信任客户端传入的公司标识。
- 迁移脚本置于 `backend/src/main/resources/db/migration/`，使用版本化、可审查、可重复执行的迁移工具；不使用数据库外键，关联一致性由业务事务校验。

## 实体

### 1. user（公司用户）

| 字段 | 类型/约束 | 说明 |
|---|---|---|
| id | BIGINT PK | 用户 ID |
| company_id | BIGINT NULL | 普通用户所属公司；平台管理员为空 |
| username | VARCHAR(64) NOT NULL | 登录标识；公司用户在公司内唯一，平台管理员全局唯一 |
| phone | VARCHAR(32) NULL | 可选登录标识；公司用户在公司内唯一，展示时脱敏 |
| password_hash | VARCHAR(255) NOT NULL | BCrypt/Argon2 hash，禁止明文 |
| status | ENUM ENABLED/DISABLED NOT NULL | 新建默认 ENABLED |
| platform_admin | BOOLEAN NOT NULL DEFAULT FALSE | 仅系统初始化产生 |
| company_admin | BOOLEAN NOT NULL DEFAULT FALSE | 平台管理员维护的公司管理员标记 |
| session_version | BIGINT NOT NULL DEFAULT 0 | 停用或安全变更时递增 |
| deleted_at | DATETIME(3) NULL | 逻辑删除时间 |

规则：平台管理员只管理公司和公司管理员；公司管理员管理本公司用户、部门、岗位、菜单、角色和用户角色。用户停用立即使其全部会话失效；恢复后必须重新登录。

### 2. company（公司/企业）

字段：`id`、`code`、`name`、`status`、`deleted_at`、审计时间。公司编码和名称全局唯一。平台管理员管理公司；公司停用立即冻结其全部公司用户访问并保留历史数据。

### 3. department（部门）

字段：`id`、`company_id`、`parent_id`、`code`、`name`、`status`、`deleted_at`、审计时间。部门支持多级树，父子不得跨公司，不能形成环；停用部门不得参与新的组织关联。

### 4. position（岗位）

字段：`id`、`company_id`、`code`、`name`、`status`、`deleted_at`、审计时间。岗位公司内编码/名称唯一，停用岗位不得参与新的组织关联。

### 5. menu（菜单）

字段：`id`、`company_id`、`parent_id`、`code`、`name`、`type`、`route`、`component`、`sort`、`status`、`deleted_at`、审计时间。菜单按公司维护；停用菜单不展示、不作为有效入口，停用父菜单级联停用下级。

### 6. role（角色）

字段：`id`、`company_id`、`code`、`name`、`description`、`status`、`deleted_at`、审计时间。角色按公司维护，普通角色只能产生本公司菜单和 CRUD 权限。

### 7. t_sys_role_menu_permission（角色菜单操作权限）

字段：`id`、`company_id`、`role_id`、`menu_id`、`query_allowed`、`create_allowed`、`update_allowed`、`delete_allowed`、审计时间。role/menu 必须属于同一公司且有效。

### 8. t_sys_user_role（用户角色关系）

字段：`id`、`company_id`、`user_id`、`role_id`、`deleted_at`、审计时间。用户和角色必须属于同一公司；同一用户可拥有多个角色，有效权限取并集；停用用户或角色后不参与计算。

### 9. t_sys_user_theme_preference（公司主题偏好）

字段：`id`、`user_id`、`company_id`、`theme_code`（`light`/`dark`）、审计时间。只允许当前公司用户写入。

### 10. t_sys_audit_log（审计日志）

字段：`id`、`request_id`、`actor_user_id`、`company_id NULL`、`action`、`resource_type`、`resource_id NULL`、`result`、`occurred_at`、客户端信息和前后摘要。审计日志只读、永久保留，敏感字段脱敏或排除。

## 关系与约束

```text
company 1 ── N user
company 1 ── N department (tree)
company 1 ── N position
company 1 ── N menu (tree)
company 1 ── N role
user N ── N role (t_sys_user_role)
role N ── N menu (t_sys_role_menu_permission with CRUD)
user 1 ── N t_sys_user_theme_preference N ── 1 company
```

- 平台管理员不属于公司，不能访问公司菜单、角色、组织和用户数据。
- 公司管理员固定拥有本公司全部管理权限，但不能访问平台公司管理或公司管理员维护接口。
- 普通用户只能通过 `t_sys_user_role → t_sys_role_menu_permission → menu` 获得菜单和 CRUD 权限。
- 所有跨表关联由服务层在同一事务中验证目标存在、未删除、启用状态和公司一致性；禁止数据库外键。
- 状态变更、删除、父菜单级联停用和角色集合更新均在事务中执行。
