package com.gizwits.lease.coupon.service;

import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.coupon.dto.CouponBuyActivityDTO;
import com.gizwits.lease.user.dto.TokenDto;

import java.util.Map;

/**
 * 优惠卷购买活动
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/05/29 18:42
 */
public interface CouponBuyActivityService {


    /**
     * 获取活动倒计时（毫秒）
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 10:50
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject<java.lang.Long>
     **/
    ResponseObject<Long> getActivityCountdown(CouponBuyActivityDTO dto);


    /**
     * 发送验证码
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 18:21
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    ResponseObject sendSmsVerify(CouponBuyActivityDTO dto);


    /**
     * 登录
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 16:02
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject<com.gizwits.lease.user.dto.TokenDto>
     **/
    ResponseObject<TokenDto> login(CouponBuyActivityDTO dto);



    /**
     * 创建 优惠券购买订单   【返回订单号】
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 21:02
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    ResponseObject<String> createCouponBuyOrder(CouponBuyActivityDTO dto);


    /**
     * 微信 预支付
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/29 18:43
     * @param chargeOrderNo
     * @param payType
     * @return java.util.Map<java.lang.String,java.lang.Object>
     **/
    Map<String, Object> prePay(String chargeOrderNo, Integer payType);


}
