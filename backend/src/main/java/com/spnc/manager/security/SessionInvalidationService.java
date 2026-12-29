package com.spnc.manager.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spnc.manager.user.UserEntity;
import com.spnc.manager.user.UserMapper;
import java.util.Set;

@Service
public class SessionInvalidationService {

	private static final String USER_SESSIONS = "spnc:session-index:user:";

	private final SessionRepository<? extends Session> sessions;

	private final StringRedisTemplate redis;

	private final UserMapper users;

	public SessionInvalidationService(SessionRepository<? extends Session> sessions, StringRedisTemplate redis,
			UserMapper users) {
		this.sessions = sessions;
		this.redis = redis;
		this.users = users;
	}

	public void register(long userId, String sessionId) {
		redis.opsForSet().add(USER_SESSIONS + userId, sessionId);
	}

	public void invalidate(String sessionId) {
		if (sessionId != null && !sessionId.isBlank())
			sessions.deleteById(sessionId);
	}

	public void invalidateCompany(long companyId) {
		users.selectList(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getCompanyId, companyId))
			.forEach(user -> invalidateUser(user.getId()));
	}

	public void invalidateUser(long userId) {
		Set<String> ids = redis.opsForSet().members(USER_SESSIONS + userId);
		if (ids != null)
			ids.forEach(this::invalidate);
		redis.delete(USER_SESSIONS + userId);
	}
}
