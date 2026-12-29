package com.spnc.manager.foundation;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class MigrationContractTest {

	@Test
	void migrationHasNoForeignKeysAndCreatesAudit() {
		try {
			String sql = Files.readString(Path.of("src/main/resources/db/migration/V1__create_core_tables.sql"))
				.toLowerCase();
			assertFalse(sql.contains("foreign key"));
			String prefixedSql = Files.readString(Path.of("src/main/resources/db/migration/V11__prefix_system_tables.sql")).toLowerCase();
			assertTrue(sql.contains("create table if not exists audit_log"));
			assertTrue(prefixedSql.contains("audit_log to t_sys_audit_log"));
			assertTrue(prefixedSql.contains("sys_user to t_sys_user"));
			String scopedSql = Files.readString(Path.of("src/main/resources/db/migration/V12__scope_user_identity_by_company.sql")).toLowerCase();
			assertTrue(scopedSql.contains("uk_user_company_username_active"));
			assertTrue(scopedSql.contains("uk_user_company_phone_active"));
		}
		catch (Exception e) {
			fail(e);
		}
	}

}
