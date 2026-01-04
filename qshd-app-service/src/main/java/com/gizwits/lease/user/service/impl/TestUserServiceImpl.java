package com.gizwits.lease.user.service.impl;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.user.entity.TestUser;
import com.gizwits.lease.user.dao.TestUserDao;
import com.gizwits.lease.user.service.TestUserService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 内测用户 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-05-30
 */
@Service
public class TestUserServiceImpl extends ServiceImpl<TestUserDao, TestUser> implements TestUserService {

	@Override
	public TestUser getTestUser(String nickname) {
		if (nickname == null) return null;
		for (TestUser testUser : selectList(null)) {
			if (nickname.matches(testUser.getNickname())) return testUser;
		}
		return null;
	}
	
}
