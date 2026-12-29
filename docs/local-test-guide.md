# 本地测试操作指南

## 1. 启动后端

使用本机 JDK 17、MySQL 和 Redis：

```bash
cd backend
export JAVA_HOME=/Users/zhaohaining/Developer/dev-soft/jdk17/jdk-17.0.20.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
# backend/src/main/resources/application-local.yml 已内置本地开发配置
# 直接启动即可；如需覆盖配置，再通过环境变量传入
mvn -o spring-boot:run -Dspring-boot.run.profiles=local
```

启动后验证：

```bash
curl http://127.0.0.1:8080/health
```

预期返回：`{"status":"UP"}`。

## 2. 启动前端

另开终端：

```bash
cd frontend
npm run dev -- --host 127.0.0.1
```

浏览器打开：<http://127.0.0.1:5173/login>。

Vite 已配置 `/api` 代理到 `http://127.0.0.1:8080`。

## 3. 初始平台管理员

- 账号：`platform-admin`
- 本地测试初始密码：由当前开发环境约定提供；生产环境必须轮换，不能沿用测试密码。

登录成功后，平台管理员可以调用平台级接口。初始数据没有公司和公司用户，因此需要先创建公司、公司管理员和测试用户。

## 4. 准备测试数据

推荐使用 MySQL 客户端执行以下最小数据集。密码字段必须使用 BCrypt/Argon2 hash，不要把明文密码写入数据库：

- 公司 A、公司 B
- `single-user` 归属公司 A
- `no-role-user` 归属公司 A 但不配置角色
- `company-admin` 归属公司 A 并设置公司管理员资格
- 至少一个部门、岗位、菜单和角色

具体字段、索引、状态和公司关联以 [`data-model.md`](../specs/001-system-manager/data-model.md) 与 Flyway 脚本为准。

## 5. 手工验收顺序

1. 使用 `platform-admin` 登录时公司编码留空，确认登录接口返回 `platformAdmin=true`。
2. 使用公司用户登录时填写所属公司编码，确认直接进入工作区。
3. 在两个公司分别创建相同用户名，使用各自公司编码登录，确认同名账号可以并存且不能跨公司登录。
4. 停用用户或公司，使用原会话请求受保护接口，确认立即返回 401/403。
5. 使用无角色用户访问业务页面，确认只能看到无权限状态，不能直接调用受保护 API。
6. 使用公司管理员执行公司内组织、菜单、角色和角色集合操作；确认不能访问平台级公司管理和公司管理员维护接口。
7. 切换 `light`/`dark` 主题，确认当前公司主题偏好能够持久化。
8. 查询审计日志，确认操作范围正确，且不包含密码、token、password_hash 或完整手机号。

## 6. 自动化验证

```bash
cd backend && mvn -o test
cd ../frontend && npm run lint
npm run typecheck
npm run test:unit
npm run build
npm run test:e2e
```

完整验收场景见 [`quickstart.md`](../specs/001-system-manager/quickstart.md)，接口契约见 [`openapi.yaml`](../specs/001-system-manager/contracts/openapi.yaml)。
