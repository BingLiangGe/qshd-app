package com.gizwits.lease.activity.service.impl;

import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.gizwits.lease.activity.entity.ActivityReceivingAddress;
import com.gizwits.lease.activity.dao.ActivityReceivingAddressDao;
import com.gizwits.lease.activity.service.ActivityReceivingAddressService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户地址 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-11-04
 */
@Service
public class ActivityReceivingAddressServiceImpl extends ServiceImpl<ActivityReceivingAddressDao, ActivityReceivingAddress> implements ActivityReceivingAddressService {

    @Autowired
    private ActivityReceivingAddressDao activityReceivingAddressDao;


}
