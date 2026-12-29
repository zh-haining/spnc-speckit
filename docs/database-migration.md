# 数据库迁移说明

迁移文件位于 `backend/src/main/resources/db/migration/`，由 Flyway 按版本执行。`V1` 创建核心表、公司边界关联索引和有效记录唯一约束；跨表关系不使用数据库外键，由业务事务校验；`V2` 幂等初始化平台管理员 hash。生产环境必须通过环境变量提供数据库凭据，并在发布前对干净库、重复执行和备份恢复进行验证。

## 系统表名前缀

V11 将既有系统表统一重命名为 `t_sys_` 前缀，应用实体与运行时 ORM 映射均使用新表名：

- `t_sys_user`
- `t_sys_company`
- `t_sys_department`
- `t_sys_position`
- `t_sys_menu`
- `t_sys_role`
- `t_sys_role_menu_permission`
- `t_sys_user_company`
- `t_sys_user_company_role`
- `t_sys_user_role`
- `t_sys_user_theme_preference`
- `t_sys_audit_log`

V1-V10 保持不变以避免 Flyway checksum 变化；V11 负责一次性完成表名迁移。
