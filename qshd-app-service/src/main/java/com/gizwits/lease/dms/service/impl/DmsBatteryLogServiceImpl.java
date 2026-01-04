package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.dms.dao.DmsBatteryLogMapper;
import com.gizwits.lease.dms.device.entity.DmsBatteryLog;
import com.gizwits.lease.dms.service.DmsBatteryLogService;
import org.springframework.stereotype.Service;

/**
 * dms 后台电池流转记录业务实现类
 */
@Service
public class DmsBatteryLogServiceImpl extends ServiceImpl<DmsBatteryLogMapper,DmsBatteryLog> implements DmsBatteryLogService {

}
