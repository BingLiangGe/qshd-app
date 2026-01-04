package com.gizwits.lease.manager.service;

import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.manager.entity.UserAgent;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhousy
 * @since 2020-05-28
 */
public interface UserAgentService extends IService<UserAgent> {

    /**
     * 代理商用户关系绑定
     * @param userId
     * @param device
     */
    Boolean userBindAgent(Integer userId, Device device);

}
