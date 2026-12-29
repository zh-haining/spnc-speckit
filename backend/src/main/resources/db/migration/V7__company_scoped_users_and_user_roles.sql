ALTER TABLE sys_user
  ADD COLUMN company_id BIGINT NULL AFTER platform_admin,
  ADD COLUMN company_admin BOOLEAN NOT NULL DEFAULT FALSE AFTER company_id;

UPDATE sys_user u
JOIN (
  SELECT user_id, MIN(company_id) AS company_id, MAX(is_company_admin) AS company_admin
  FROM user_company
  WHERE status = 'ENABLED' AND deleted_at IS NULL
  GROUP BY user_id
) g ON g.user_id = u.id
SET u.company_id = g.company_id,
    u.company_admin = g.company_admin;

CREATE TABLE IF NOT EXISTS user_role (
  id BIGINT NOT NULL AUTO_INCREMENT,
  company_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  deleted_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_role_active (user_id, role_id, (IF(deleted_at IS NULL, 1, NULL))),
  KEY idx_user_role_company_user (company_id, user_id),
  KEY idx_user_role_company_role (company_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO user_role (company_id, user_id, role_id, deleted_at, created_at, updated_at)
SELECT ucr.company_id, uc.user_id, ucr.role_id, ucr.deleted_at, ucr.created_at, ucr.updated_at
FROM user_company_role ucr
JOIN user_company uc ON uc.id = ucr.user_company_id
JOIN sys_user u ON u.id = uc.user_id AND u.company_id = uc.company_id
LEFT JOIN user_role ur ON ur.user_id = uc.user_id AND ur.role_id = ucr.role_id
WHERE ur.id IS NULL;
