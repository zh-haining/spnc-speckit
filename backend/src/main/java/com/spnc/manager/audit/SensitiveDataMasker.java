package com.spnc.manager.audit;

import org.springframework.stereotype.Component;

@Component
public class SensitiveDataMasker {

	public String maskPhone(String phone) {
		if (phone == null || phone.length() < 8)
			return "***";
		return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
	}

	public String rejectSecret(String field) {
		return "[REDACTED]";
	}

}
