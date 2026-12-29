package com.spnc.manager.foundation;

import com.spnc.manager.security.CompanyContext;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContextSmokeTest {

	@Test
	void contextIsThreadLocalAndCanBeCleared() {
		CompanyContext.set(42L);
		assertEquals(42L, CompanyContext.getRequired());
		CompanyContext.clear();
		assertNull(CompanyContext.get());
	}

}
