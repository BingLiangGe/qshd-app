package com.gizwits.lease.coupon.service.impl;

import com.gizwits.lease.coupon.entity.CouponUserActionLog;
import com.gizwits.lease.coupon.dao.CouponUserActionLogDao;
import com.gizwits.lease.coupon.service.CouponUserActionLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 活动，用户的动作记录，前端请求提交 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-06-01
 */
@Service
public class CouponUserActionLogServiceImpl extends ServiceImpl<CouponUserActionLogDao, CouponUserActionLog> implements CouponUserActionLogService {
	
}
