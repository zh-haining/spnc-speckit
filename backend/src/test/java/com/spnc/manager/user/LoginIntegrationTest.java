package com.spnc.manager.user;

import com.spnc.manager.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class LoginIntegrationTest {

	@Test
	void invalidCredentialsUseGenericBusinessError() {
		UserMapper mapper = Mockito.mock(UserMapper.class);
		var service = new AuthService(mapper, Mockito.mock(com.spnc.manager.company.CompanyMapper.class),
				new BCryptPasswordEncoder(), Mockito.mock(com.spnc.manager.security.SessionInvalidationService.class));
		Mockito.when(mapper.selectOne(Mockito.any())).thenReturn(null);
		BusinessException ex = assertThrows(BusinessException.class,
				() -> service.authenticate("missing-company", "missing", "wrongpass1"));
		assertEquals("AUTH_INVALID_CREDENTIALS", ex.getCode().name());
		assertEquals("账号或密码错误", ex.getMessage());
	}

}
