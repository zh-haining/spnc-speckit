package com.spnc.manager.user;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class LoginContractTest {

	@Test
	void contractContainsAuthenticationEndpoints() throws Exception {
		String spec = Files.readString(Path.of("../specs/001-system-manager/contracts/openapi.yaml"));
		assertAll(() -> assertTrue(spec.contains("/auth/login")),
				() -> assertTrue(spec.contains("/auth/me")),
				() -> assertTrue(spec.contains("/auth/refresh")));
	}

}
