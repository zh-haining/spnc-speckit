package com.spnc.manager.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccessControlTest {

	@Test
	void platformPrincipalIsRecognized() {
		assertTrue(new SpncPrincipal(1L, "platform", true).platformAdmin());
	}

	@Test
	void normalPrincipalIsNotPlatformAdmin() {
		assertFalse(new SpncPrincipal(1L, "user", false).platformAdmin());
	}

}
