package com.spnc.manager.company;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GrantValidationTest {

	@Test
	void grantDefaultsAreExplicit() {
		var g = new UserCompanyEntity();
		g.setStatus("ENABLED");
		g.setIsCompanyAdmin(false);
		g.setSessionVersion(0L);
		assertAll(() -> assertEquals("ENABLED", g.getStatus()), () -> assertFalse(g.getIsCompanyAdmin()),
				() -> assertEquals(0L, g.getSessionVersion()));
	}

}
