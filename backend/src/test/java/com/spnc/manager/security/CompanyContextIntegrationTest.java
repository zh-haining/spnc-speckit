package com.spnc.manager.security;

import com.spnc.manager.common.BusinessException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompanyContextIntegrationTest {

	@Test
	void contextIsClearedBetweenRequests() {
		CompanyContext.set(7L);
		assertEquals(7L, CompanyContext.getRequired());
		CompanyContext.clear();
		assertNull(CompanyContext.get());
	}

	@Test
	void missingContextCannotBeRead() {
		CompanyContext.clear();
		assertThrows(BusinessException.class, CompanyContext::getRequired);
	}

}
