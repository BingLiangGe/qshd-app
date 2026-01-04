package com.gizwits.lease.user.service;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.user.entity.TestUser;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 内测用户 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-05-30
 */
public interface TestUserService extends IService<TestUser> {

	TestUser getTestUser(String nickname);

}
