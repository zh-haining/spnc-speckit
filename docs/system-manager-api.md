# 管理系统 API

REST 契约以 `specs/001-system-manager/contracts/openapi.yaml` 为准。受保护接口使用 Spring Session Cookie，并由后端即时校验用户状态、公司状态、`t_sys_user.company_id` 公司归属和操作权限。错误响应包含 requestId、稳定错误码和不泄露认证秘密的提示。
