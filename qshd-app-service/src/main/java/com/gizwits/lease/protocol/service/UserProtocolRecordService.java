package com.gizwits.lease.protocol.service;

import com.gizwits.lease.protocol.entity.UserProtocolRecord;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-05-20
 */
public interface UserProtocolRecordService extends IService<UserProtocolRecord> {

    /**
     * 根据用户id查询协议记录
     * @param userId
     * @return
     */
    UserProtocolRecord getUserProtocolRecordByUserId(Integer userId);
	
}
