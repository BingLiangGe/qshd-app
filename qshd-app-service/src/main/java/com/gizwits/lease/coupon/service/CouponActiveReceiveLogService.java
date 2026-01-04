package com.gizwits.lease.coupon.service;

import com.gizwits.lease.coupon.entity.CouponActiveReceiveLog;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 通用城市活动参与记录 服务类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-21
 */
public interface CouponActiveReceiveLogService extends IService<CouponActiveReceiveLog> {
    /**
     * 统计买一送一购买总数
     * @param userId
     * @param buyActiveId
     * @return
     */
	Integer getBuyOneCount(Integer userId,Integer buyActiveId);

    /**
     * 获取买一送一活动记录
     * @param userId
     * @param buyActiveId
     * @return
     */
    CouponActiveReceiveLog getBuyOneReceiveLog(Integer userId,Integer buyActiveId);
}
