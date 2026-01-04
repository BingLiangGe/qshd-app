package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.CouponDataService;

import com.gizwits.lease.coupon.service.CouponService;

import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.CouponStatusType;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.enums.UserMessageType;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserMessage;
import com.gizwits.lease.user.service.UserMessageService;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.IntegralUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 异步执行返卷
 */
@Component
public class CouponCommonServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger("COUPON_LOGGER");
    private static final Integer Num = 0;  //表示个人领取数量不做限制

    @Autowired
    private CouponService couponService;

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private UserMessageService userMessageService;

    @Autowired
    private InviterInfoService inviterInfoService;

    /**
     *  创建优惠券（coupon_key,coupon_date插入数据）
     * @param userId 用户id
     * @param date 时间（同一类型模板有多个符合时间条件，取全部）
     * @param grantCondition  条件
     * @param inviterInfo  邀请
     * @return
     */

    public boolean grantOldBeltNewCoupon(Integer userId, Date date, Integer grantCondition, InviterInfo inviterInfo){
        // TODO 同一类型优惠券模板有个多，如果符合反卷条件，全部返卷
        //取地区
        TimePackageOrder order = timePackageOrderService.getNewTimePackageOrder(userId);
        if(Objects.nonNull(order)){
            //1、根据类型、时间查询优惠券模板   // 当时产品设计有问题，实际这里只会有一个coupon！！！
            List<Coupon> couponList = couponService.getCouponByTypeAndTime(grantCondition, date,order.getProvince(),order.getCity());
            if(!ParamUtil.isNullOrEmptyOrZero(couponList)){
                //修改，只取第一个活动，有可能重复发券！！！ 2020-03-09
                Coupon coupon = couponList.get(0);
                int i = 0;
                //邀请且在活动时间内购买了月卡，才返券
//                if(inviterInfo.getPayTime().after(coupon.getGrantEndTime())){ // 在活动结束时间之后不返
//                    return false;
//                }
                int couponNumber = coupon.getCouponNumber();
                // 同一优惠券模板创建的优惠券数量
                int typeCount = couponDataService.getTypeCount(coupon.getCouponId());
                // 判断优惠券总数,自动结束
                if(typeCount >= couponNumber){
                    coupon.setStatus(CouponStatusType.END.getCode());
                    couponService.updateById(coupon);
                    return false;
                }
                //判断是否满足个人领取数量限制
                Integer peopleNumber = coupon.getPeopleLimitNumber();
                // 当前用户领取的数量
                Integer userCount = couponDataService.getCouponCount(coupon.getCouponId(),userId);
                // 判断是否满足优惠券数量限制 ,排除个人不限领情况
                if(!Num.equals(peopleNumber) && userCount >= peopleNumber){
                    return false;
                }
                //2、生成卷，插入coupon_key
                CouponKey couponKey = couponService.generateDataLong(coupon, userId);
                //3、生成卷的记录，插入coupon_date
                if(Objects.nonNull(couponKey)){
                    generateCouponData(couponKey);
                    i ++;
                    logger.info("COUPON_NEW 1:用户 {},优惠券 {},已返券！",userId,couponKey.getCouponKey());

                    inviterInfo.setIsCoupon(ReturnCouponType.REWIND.getCode());
                    inviterInfo.setUtime(new Date());
                    if(inviterInfoService.updateById(inviterInfo)){
                        logger.info("COUPON_NEW 2 :用户 {}，优惠券 {},标识已返券！", userId,couponKey.getCouponKey());
                    }

                    //添加流水
                    createCouponFlow(couponKey);

                    // 添加积分
                    try {
                        IntegralUtil.createIntegralRecords(StrategyKey.OLD_WITH_NEW.getCode(),userId,null);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    // 添加消息通知
                    // 存入待推送消息记录
                    UserMessage userMessage = new UserMessage();
                    userMessage.setCtime(new Date());
                    userMessage.setMessage("您有新的优惠卷提醒");
                    userMessage.setStatus(0);
                    userMessage.setType(UserMessageType.COUPON.getCode());
                    userMessage.setUserId(userId);

                    userMessageService.insert(userMessage);
                }
                if (i > 0) {
                    return true;
                } else {
                    return false;
                }
            } else {  //无老带新活动
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setUtime(new Date());
                inviterInfo.setInvalidType(InvalidType.NO_ACTIVICTY.getCode());
                inviterInfo.updateById();
            }
        } else { //邀请人无月卡
            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
            inviterInfo.setUtime(new Date());
            inviterInfo.setInvalidType(InvalidType.NO_PACKAGE.getCode());
            inviterInfo.updateById();
        }

        return false;
    }



    public void generateCouponData(CouponKey couponKey){
        couponDataService.generateCouponData(couponKey,null,null);
    }

    public void createCouponFlow(CouponKey couponKey){
        BigDecimal fee = new BigDecimal(0);
        if(couponKey.getType().equals(CouponType.IMMEDIATE.getCode())){
            BigDecimal dayFee = DateForFeeUtil.dateFee(couponKey.getCity());
            fee = dayFee.multiply(new BigDecimal(couponKey.getNum()));
        }else {
            fee = new BigDecimal(couponKey.getFree());
        }
        //添加流水
        DateForFeeUtil.createFlow(1,1,1,1,fee,
                new BigDecimal(0),couponKey.getUserId(),
                CapitalFlowType.OLD_WITH_NEW_COUPONS.getCode(),false,1);
    }


    /**
     * 定制老带新发放券
     */
    public void guangZhougrantOldBeltNewCoupon(Integer returnCount, Integer couponId,  List<InviterInfo> list){
        Coupon coupon = couponService.selectOne(new EntityWrapper<Coupon>().eq("coupon_id", couponId));
        Integer userId = list.get(0).getInviterId();
        Date nowDate = new Date();
        for(int i = 0; i < returnCount; i++ ){
            int couponNumber = coupon.getCouponNumber();
            //判断是否满足个人领取数量限制
            Integer peopleNumber = coupon.getPeopleLimitNumber();
            // 同一优惠券模板创建的优惠券数量
            int typeCount = couponDataService.getTypeCount(coupon.getCouponId());
            // 判断优惠券总数,自动结束
            if(typeCount >= couponNumber){
                coupon.setStatus(CouponStatusType.END.getCode());
                couponService.updateById(coupon);
                break;
            }
            // 当前用户领取的数量
            Integer userCount = couponDataService.getCouponCount(coupon.getCouponId(),userId);
            // 判断是否满足优惠券数量限制 ,排除个人不限领情况
            if(!Num.equals(peopleNumber) && userCount >= peopleNumber){
                break;
            }
            //2、生成卷，插入coupon_key
            CouponKey couponKey = couponService.generateDataLong(coupon, userId);
            //3、生成卷的记录，插入coupon_date
            if(Objects.nonNull(couponKey)){
                generateCouponData(couponKey);
                logger.info("COUPON_NEW 2:用户 {},优惠券 {},已返券！",userId,couponKey.getCouponKey());
                List<InviterInfo> inviterInfos ;
                int count = CouponKeyServiceImpl.COUNT;
                if(i == 0){
                     inviterInfos = list.subList(0, count);
                } else {
                    int index = i * count;
                    int end = (i + 1) * count;
                    inviterInfos = list.subList(index, end);
                }
                for(InviterInfo inviterInfo : inviterInfos){
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setIsCoupon(ReturnCouponType.REWIND.getCode());
                }
                inviterInfoService.updateBatchById(inviterInfos);

                //添加流水
                createCouponFlow(couponKey);

                // 添加积分
                try {
                    IntegralUtil.createIntegralRecords(StrategyKey.OLD_WITH_NEW.getCode(),userId,null);
                } catch (IOException e) {
                    e.printStackTrace();
                }

                // 添加消息通知
                // 存入待推送消息记录
                UserMessage userMessage = new UserMessage();
                userMessage.setCtime(new Date());
                userMessage.setMessage("您有新的优惠卷提醒");
                userMessage.setStatus(0);
                userMessage.setType(UserMessageType.COUPON.getCode());
                userMessage.setUserId(userId);

                userMessageService.insert(userMessage);
            }

        }

    }




}
