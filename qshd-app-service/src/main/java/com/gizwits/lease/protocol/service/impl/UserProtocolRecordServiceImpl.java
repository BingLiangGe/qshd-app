package com.gizwits.lease.protocol.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.protocol.entity.UserProtocolRecord;
import com.gizwits.lease.protocol.dao.UserProtocolRecordDao;
import com.gizwits.lease.protocol.service.UserProtocolRecordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-05-20
 */
@Service
public class UserProtocolRecordServiceImpl extends ServiceImpl<UserProtocolRecordDao, UserProtocolRecord> implements UserProtocolRecordService {

    @Override
    public UserProtocolRecord getUserProtocolRecordByUserId(Integer userId) {
        EntityWrapper<UserProtocolRecord> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId);
        UserProtocolRecord userProtocolRecord = selectOne(wrapper);
        return userProtocolRecord;
    }
}
