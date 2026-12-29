package com.spnc.manager.security;

import java.io.Serializable;

public record SpncPrincipal(Long userId, String username, boolean platformAdmin, boolean companyAdmin,
		Long companyId) implements Serializable {

	public SpncPrincipal(Long userId, String username, boolean platformAdmin) {
		this(userId, username, platformAdmin, false, null);
	}

}
