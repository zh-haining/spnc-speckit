# Tasks: 管理系统基础能力

## Phase 1: 基础设施

- [X] T001 配置后端 Java 17、Spring Boot、Security、Redis Session、MyBatis-Plus、Flyway 和测试依赖 `backend/pom.xml`
- [X] T002 配置前端 Vue、TypeScript、Vite、Pinia、Router、Element Plus、Vitest、Playwright `frontend/package.json`
- [X] T003 创建核心表和版本迁移 `backend/src/main/resources/db/migration/V1__create_core_tables.sql`
- [X] T004 初始化平台管理员 `backend/src/main/resources/db/migration/V2__create_seed_admin.sql`
- [X] T005 实现认证、CompanyContext、统一异常、审计和 Redis 会话 `backend/src/main/java/com/spnc/manager/{security,common,audit}`

## Phase 2: 单公司用户模型

- [X] T006 增加 `t_sys_user.company_id`、`company_admin` 和 `t_sys_user_role` 迁移 `V7__company_scoped_users_and_user_roles.sql`
- [X] T007 处理历史跨公司数据的歧义归属 `V10__clear_ambiguous_multi_company_users.sql`
- [X] T008 实现用户实体、公司归属、公司管理员和公司内用户 CRUD `backend/src/main/java/com/spnc/manager/user/`
- [X] T009 平台管理员只开放公司和公司管理员接口 `CompanyController.java`、`UserController.java`
- [X] T010 普通用户登录后自动进入唯一所属公司，平台管理员不建立公司上下文 `AuthService.java`、`AuthController.java`

## Phase 3: 公司内组织和权限

- [X] T011 实现部门和岗位 CRUD 及公司隔离 `backend/src/main/java/com/spnc/manager/organization/`
- [X] T012 实现公司菜单和角色 CRUD `backend/src/main/java/com/spnc/manager/permission/PermissionManagementController.java`
- [X] T013 实现角色菜单 CRUD 权限矩阵 `RoleMenuPermissionEntity.java`、`PermissionManagementService.java`
- [X] T014 实现用户角色关系 CRUD `UserRoleEntity.java`、`UserRoleMapper.java`、`UserCompanyRoleController.java`
- [X] T015 实现 `t_sys_user_role → t_sys_role_menu_permission → menu` 权限计算和父目录补全 `PermissionCalculator.java`、`PermissionController.java`
- [X] T016 按具体菜单编码接入接口鉴权，禁止父目录编码越权 `OrganizationController.java`、`UserController.java`、`PermissionManagementController.java`

## Phase 4: 前端管理工作区

- [X] T017 平台管理只显示公司管理和公司管理员 `WorkspaceLayout.vue`、`router/index.ts`
- [X] T018 公司用户页面区分平台公司管理员和公司内用户 `views/platform/UserView.vue`
- [X] T019 实现用户角色分配页面 `views/permission/UserRoleView.vue`
- [X] T020 动态菜单从 `/api/permissions/effective` 渲染，不硬编码公司业务菜单 `WorkspaceLayout.vue`、`stores/permission.ts`
- [X] T021 移除跨公司上下文旧入口 `router/index.ts`、`CompanyGrantView.vue`

## Phase 5: 验证和发布

- [X] T022 验证平台管理员无公司菜单和公司接口权限
- [X] T023 验证公司管理员创建用户、角色、菜单并分配用户角色
- [X] T024 验证普通用户只看到角色授予的菜单，未授权接口返回 403
- [X] T025 运行后端 `mvn -q -o clean test`
- [X] T026 运行前端 typecheck、unit、build、e2e、lint
- [X] T027 更新数据模型、OpenAPI、quickstart、发布说明和 ADR
