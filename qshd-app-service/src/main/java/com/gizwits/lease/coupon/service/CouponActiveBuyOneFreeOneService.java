package com.gizwits.lease.coupon.service;

import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveRegDto;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.user.entity.User;

/**
 * <p>
 * 买一送一活动 服务类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-27
 */
public interface CouponActiveBuyOneFreeOneService extends IService<CouponActiveBuyOneFreeOne> {
    /**
     * 更新活动参与记录
     * @param userId
     * @param buyOneActiveId
     * @param chargeOrderNo
     * @param giveChargeOrderNo
     * @return
     */
    boolean updataCouponActiveRecoveLog(Integer userId,Integer buyOneActiveId,String chargeOrderNo,String giveChargeOrderNo);
    /**
     * 查询有效的活动ID
     * @param activeID
     * @return
     */
    CouponActiveBuyOneFreeOne findActiveBuyOne(Integer activeID);

    /**
     * 核验活动是否有效
     * @param couponActiveBuyOneFreeOne
     * @param activeRegDto
     * @param user
     * @return
     */
    ResponseObject checkActiveBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne,ReceiveCouponActiveRegDto activeRegDto, User user);

    /**
     * 核验活动是否有效  返回布尔型
     * @param couponActiveBuyOneFreeOne
     * @param activeRegDto
     * @param user
     * @return
     */
    boolean checkboolActiveBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne,ReceiveCouponActiveRegDto activeRegDto, User user);
}
