package com.spnc.manager.audit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AuditLogIntegrationTest {

	@Test
	void phoneIsMaskedForAudit() {
		assertEquals("138****5678", new SensitiveDataMasker().maskPhone("13812345678"));
	}

	@Test
	void shortPhoneDoesNotLeak() {
		assertEquals("***", new SensitiveDataMasker().maskPhone("123"));
	}

}
