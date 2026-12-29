CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  phone VARCHAR(32) NULL,
  password_hash VARCHAR(255) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED',
  platform_admin BOOLEAN NOT NULL DEFAULT FALSE,
  session_version BIGINT NOT NULL DEFAULT 0,
  deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  created_by BIGINT NULL, updated_by BIGINT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username_active (username, (IF(deleted_at IS NULL, 1, NULL))),
  UNIQUE KEY uk_user_phone_active (phone, (IF(deleted_at IS NULL, 1, NULL))),
  CONSTRAINT ck_user_status CHECK (status IN ('ENABLED','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS company (
  id BIGINT NOT NULL AUTO_INCREMENT, code VARCHAR(64) NOT NULL, name VARCHAR(128) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED', deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  created_by BIGINT NULL, updated_by BIGINT NULL, PRIMARY KEY(id),
  UNIQUE KEY uk_company_code_active (code, (IF(deleted_at IS NULL, 1, NULL))),
  UNIQUE KEY uk_company_name_active (name, (IF(deleted_at IS NULL, 1, NULL))),
  CONSTRAINT ck_company_status CHECK (status IN ('ENABLED','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS department (
  id BIGINT NOT NULL AUTO_INCREMENT, company_id BIGINT NOT NULL, parent_id BIGINT NULL,
  code VARCHAR(64) NOT NULL, name VARCHAR(128) NOT NULL, status VARCHAR(16) NOT NULL DEFAULT 'ENABLED', deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), created_by BIGINT NULL, updated_by BIGINT NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_department_company_id (company_id,id),
  UNIQUE KEY uk_department_code_active (company_id, code, (IF(deleted_at IS NULL, 1, NULL))),
  UNIQUE KEY uk_department_name_active (company_id, name, (IF(deleted_at IS NULL, 1, NULL))),
  KEY idx_department_parent (company_id,parent_id),
  CONSTRAINT ck_department_status CHECK (status IN ('ENABLED','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `position` (
  id BIGINT NOT NULL AUTO_INCREMENT, company_id BIGINT NOT NULL, code VARCHAR(64) NOT NULL, name VARCHAR(128) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED', deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), created_by BIGINT NULL, updated_by BIGINT NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_position_company_id (company_id,id),
  UNIQUE KEY uk_position_code_active (company_id, code, (IF(deleted_at IS NULL, 1, NULL))), UNIQUE KEY uk_position_name_active (company_id,name,(IF(deleted_at IS NULL,1,NULL))),
  CONSTRAINT ck_position_status CHECK(status IN ('ENABLED','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS user_company (
  id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, company_id BIGINT NOT NULL, status VARCHAR(16) NOT NULL DEFAULT 'ENABLED',
  is_company_admin BOOLEAN NOT NULL DEFAULT FALSE, department_id BIGINT NULL, position_id BIGINT NULL, session_version BIGINT NOT NULL DEFAULT 0, deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), created_by BIGINT NULL, updated_by BIGINT NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_user_company_id (user_id,company_id,(IF(deleted_at IS NULL,1,NULL))), KEY idx_user_company_company (company_id,status,user_id), KEY idx_user_company_user (user_id,status,company_id),
  CONSTRAINT ck_user_company_status CHECK(status IN ('ENABLED','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS menu (
  id BIGINT NOT NULL AUTO_INCREMENT, company_id BIGINT NOT NULL, parent_id BIGINT NULL, code VARCHAR(64) NOT NULL, name VARCHAR(128) NOT NULL,
  type VARCHAR(16) NOT NULL, route VARCHAR(255) NULL, component VARCHAR(255) NULL, sort INT NOT NULL DEFAULT 0, status VARCHAR(16) NOT NULL DEFAULT 'ENABLED', deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), created_by BIGINT NULL, updated_by BIGINT NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_menu_company_id(company_id,id), UNIQUE KEY uk_menu_code_active(company_id,code,(IF(deleted_at IS NULL,1,NULL))), UNIQUE KEY uk_menu_name_active(company_id,name,(IF(deleted_at IS NULL,1,NULL))), KEY idx_menu_parent(company_id,parent_id), CONSTRAINT ck_menu_status CHECK(status IN ('ENABLED','DISABLED')), CONSTRAINT ck_menu_type CHECK(type IN ('DIRECTORY','PAGE','ACTION'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS role (
  id BIGINT NOT NULL AUTO_INCREMENT, company_id BIGINT NOT NULL, code VARCHAR(64) NOT NULL, name VARCHAR(128) NOT NULL, description VARCHAR(500) NULL, status VARCHAR(16) NOT NULL DEFAULT 'ENABLED', deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), created_by BIGINT NULL, updated_by BIGINT NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_role_company_id(company_id,id), UNIQUE KEY uk_role_code_active(company_id,code,(IF(deleted_at IS NULL,1,NULL))), UNIQUE KEY uk_role_name_active(company_id,name,(IF(deleted_at IS NULL,1,NULL))), CONSTRAINT ck_role_status CHECK(status IN ('ENABLED','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS role_menu_permission (
  id BIGINT NOT NULL AUTO_INCREMENT, company_id BIGINT NOT NULL, role_id BIGINT NOT NULL, menu_id BIGINT NOT NULL, query_allowed BOOLEAN NOT NULL DEFAULT FALSE, create_allowed BOOLEAN NOT NULL DEFAULT FALSE, update_allowed BOOLEAN NOT NULL DEFAULT FALSE, delete_allowed BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), PRIMARY KEY(id), UNIQUE KEY uk_role_menu(role_id,menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS user_company_role (
  id BIGINT NOT NULL AUTO_INCREMENT, company_id BIGINT NOT NULL, user_company_id BIGINT NOT NULL, role_id BIGINT NOT NULL, deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), PRIMARY KEY(id), UNIQUE KEY uk_ucr(user_company_id,role_id,(IF(deleted_at IS NULL,1,NULL)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS user_theme_preference (
  id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, company_id BIGINT NOT NULL, theme_code VARCHAR(16) NOT NULL DEFAULT 'light', created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), PRIMARY KEY(id), UNIQUE KEY uk_theme_user_company(user_id,company_id), CONSTRAINT ck_theme_code CHECK(theme_code IN ('light','dark'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS audit_log (
  id BIGINT NOT NULL AUTO_INCREMENT, request_id VARCHAR(128) NOT NULL, actor_user_id BIGINT NULL, company_id BIGINT NULL, action VARCHAR(64) NOT NULL, resource_type VARCHAR(64) NOT NULL, resource_id BIGINT NULL, result VARCHAR(16) NOT NULL, occurred_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), client_ip VARCHAR(64) NULL, user_agent VARCHAR(512) NULL, before_summary JSON NULL, after_summary JSON NULL, error_code VARCHAR(64) NULL,
  PRIMARY KEY(id), KEY idx_audit_company_time(company_id,occurred_at), KEY idx_audit_actor_time(actor_user_id,occurred_at), KEY idx_audit_resource(resource_type,resource_id,occurred_at), KEY idx_audit_request(request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
