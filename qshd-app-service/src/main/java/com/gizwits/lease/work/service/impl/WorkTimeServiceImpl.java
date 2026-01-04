package com.gizwits.lease.work.service.impl;

import com.gizwits.lease.work.entity.WorkTime;
import com.gizwits.lease.work.dao.WorkTimeDao;
import com.gizwits.lease.work.service.WorkTimeService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 上门时段 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-04-04
 */
@Service
public class WorkTimeServiceImpl extends ServiceImpl<WorkTimeDao, WorkTime> implements WorkTimeService {
	
}
