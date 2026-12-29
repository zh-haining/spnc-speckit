package com.spnc.manager.config;

import com.spnc.manager.security.CompanyContextFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.session.web.http.DefaultCookieSerializer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final com.spnc.manager.security.CompanyAuthorizationService companyAuthorizationService;

	public SecurityConfig(com.spnc.manager.security.CompanyAuthorizationService companyAuthorizationService) {
		this.companyAuthorizationService = companyAuthorizationService;
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean(name = "cookieSerializer")
	DefaultCookieSerializer cookieSerializer() {
		DefaultCookieSerializer serializer = new DefaultCookieSerializer();
		serializer.setCookieName("SESSION");
		serializer.setUseHttpOnlyCookie(true);
		serializer.setSameSite("Lax");
		return serializer;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.securityContext(c -> c.requireExplicitSave(false))
			.csrf(c -> c.disable())
			.authorizeHttpRequests(a -> a.requestMatchers("/api/auth/login", "/api/auth/account-companies", "/actuator/health", "/health")
				.permitAll()
				.anyRequest()
				.authenticated())
			.exceptionHandling(
					e -> e.authenticationEntryPoint((q, r, x) -> r.sendError(HttpServletResponse.SC_UNAUTHORIZED)))
			.addFilterAfter(new CompanyContextFilter(companyAuthorizationService), AnonymousAuthenticationFilter.class);
		return http.build();
	}

}
