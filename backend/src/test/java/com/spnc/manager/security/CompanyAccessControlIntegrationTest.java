package com.spnc.manager.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompanyAccessControlIntegrationTest {

	@Test
	void platformAdminBypassesCompanyPermission() {
		assertTrue(new SpncPrincipal(1L, "p", true).platformAdmin());
	}

	@Test
	void ordinaryUserIsNotPlatformAdmin() {
		assertFalse(new SpncPrincipal(2L, "u", false).platformAdmin());
	}

}
