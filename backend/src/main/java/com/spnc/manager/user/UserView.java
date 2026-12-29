package com.spnc.manager.user;

public record UserView(Long id, String username, String phone, String status, boolean platformAdmin,
		boolean companyAdmin, Long companyId) {
	public static UserView from(UserEntity x) {
		return new UserView(x.getId(), x.getUsername(), mask(x.getPhone()), x.getStatus(),
				Boolean.TRUE.equals(x.getPlatformAdmin()), Boolean.TRUE.equals(x.getCompanyAdmin()), x.getCompanyId());
	}

	private static String mask(String phone) {
		if (phone == null || phone.length() < 8)
			return phone == null ? null : "***";
		return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
	}
}
