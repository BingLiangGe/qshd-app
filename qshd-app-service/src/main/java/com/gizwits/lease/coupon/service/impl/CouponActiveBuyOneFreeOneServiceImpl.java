package com.gizwits.lease.coupon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveRegDto;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.entity.CouponActiveReceiveLog;
import com.gizwits.lease.coupon.service.CouponActiveBuyOneFreeOneService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.coupon.service.CouponActiveReceiveLogService;
import com.gizwits.lease.coupon.service.CouponKeyService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 买一送一活动 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-27
 */
@Service
public class CouponActiveBuyOneFreeOneServiceImpl extends ServiceImpl<CouponActiveBuyOneFreeOneDao, CouponActiveBuyOneFreeOne> implements CouponActiveBuyOneFreeOneService {

    private static final Logger logger = LoggerFactory.getLogger(CouponActiveBuyOneFreeOneService.class);
    @Autowired
    private CouponService couponService;
    @Autowired
    private CouponKeyService couponKeyService;
    @Autowired
    private CouponActiveReceiveLogService couponActiveReceiveLogService;

    /**
     * 更新活动参与记录
     *
     * @param userId
     * @param buyOneActiveId
     * @param chargeOrderNo
     * @param giveChargeOrderNo
     * @return
     */
    @Override
    public boolean updataCouponActiveRecoveLog(Integer userId, Integer buyOneActiveId, String chargeOrderNo, String giveChargeOrderNo) {
       CouponActiveReceiveLog log= couponActiveReceiveLogService.getBuyOneReceiveLog(userId,buyOneActiveId);
        if(Objects.nonNull(log)){
            log.setChargeOrderNo(chargeOrderNo);
            log.setGiveChargeOrderNo(giveChargeOrderNo);
            return log.updateById();
        }
        return false;
    }

    /**
     * 查询有效的活动ID
     *
     * @param activeID
     * @return
     */
    @Override
    public CouponActiveBuyOneFreeOne findActiveBuyOne(Integer activeID) {
        Wrapper<CouponActiveBuyOneFreeOne> wrapper =new EntityWrapper<>();
        wrapper.eq("id",activeID);
        wrapper.eq("is_deleted",0);
        wrapper.last("limit 1");
        return selectOne(wrapper);
    }

    /**
     * 核验活动是否有效
     * 超出数量时，会抛出异常
     * 其他则返回false
     * 全部符合返回true
     *
     * @param couponActiveBuyOneFreeOne
     * @param activeRegDto
     * @param user
     * @return
     */
    @Override
    public boolean checkboolActiveBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne,ReceiveCouponActiveRegDto activeRegDto, User user) {

        //活动类型  0为优惠券  1为买一送一   2 优惠券和买一送一
        switch (couponActiveBuyOneFreeOne.getType()){
            case 0:
                return checkboolCoupon(activeRegDto,user);
            case 1:
                return checkboolBuyOne(couponActiveBuyOneFreeOne);
            case 2:
                return checkboolCouponAndBuyOne(couponActiveBuyOneFreeOne,activeRegDto,user);
        }
        return false;
    }

    /**
     * 核验活动是否有效
     * 超出数量时，会抛出异常
     * 其他则返回false
     * 全部符合返回true
     *
     * @param couponActiveBuyOneFreeOne
     * @param activeRegDto
     * @param user
     * @return
     */
    @Override
    public ResponseObject checkActiveBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne,ReceiveCouponActiveRegDto activeRegDto, User user) {

        //活动类型  0为优惠券  1为买一送一   2 优惠券和买一送一
        switch (couponActiveBuyOneFreeOne.getType()){
            case 0:
                return checkCoupon(activeRegDto,user);
            case 1:
                return checkBuyOne(couponActiveBuyOneFreeOne,user);
            case 2:
                return checkCouponAndBuyOne(couponActiveBuyOneFreeOne,activeRegDto,user);
        }
        return new ResponseObject("-1", "活动已失效");
    }

    /**
     * 检查优惠券活动和买一送一活动
     * @param couponActiveBuyOneFreeOne
     * @param activeRegDto
     * @param user
     * @return
     */
    private ResponseObject checkCouponAndBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne,ReceiveCouponActiveRegDto activeRegDto, User user){
        ResponseObject responseObject = checkCoupon(activeRegDto,user);
        if(responseObject.getCode().equals("200")){
            responseObject = checkBuyOne(couponActiveBuyOneFreeOne,user);
        }
        return responseObject;
    }


    /**
     * 检查优惠券
     * @param activeRegDto
     * @param user
     * @return
     */
    private ResponseObject checkCoupon(ReceiveCouponActiveRegDto activeRegDto, User user){
        Coupon coupon = couponService.selectById(activeRegDto.getActiveId());
        if (Objects.isNull(coupon)) {
            logger.error("买一送一活动不存在|{}", JSONObject.toJSONString(activeRegDto));
            return new ResponseObject("-1", "活动不存在");
        }
        if (Objects.isNull(coupon.getShareHash())) {
            logger.error("买一送一该活动无签名，校验失败{}|{}", coupon.getCouponId(),JSONObject.toJSONString(activeRegDto));
            return new ResponseObject("-1", "活动签名校验失败");
        }
        if (!coupon.getShareHash().equals(activeRegDto.getVerifySign())) {
            logger.error("买一送一活动签名校验失败|{}", JSONObject.toJSONString(activeRegDto));
            return new ResponseObject("-1", "活动签名校验失败");
        }
        boolean checkcoupon = couponKeyService.checkActiveCoupon(coupon, user);
        if (!checkcoupon) {
            return new ResponseObject("-1", "活动已失效");
        }
        return new ResponseObject("200");
    }

    /**
     * 校验买一送一
     * @param couponActiveBuyOneFreeOne
     * @param user
     * @return
     */
    private ResponseObject checkBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne, User user){
        Date nowData =new Date();
        //判断活动时间
        if(couponActiveBuyOneFreeOne.getStatTime().getTime()>nowData.getTime()){
            logger.error("该城市活动还未开始|{}",JSONObject.toJSONString(couponActiveBuyOneFreeOne));
            return new ResponseObject("-1", "该城市活动还未开始");
        }else if(couponActiveBuyOneFreeOne.getEndTime().getTime()<nowData.getTime()){
            logger.error("该城市活动已结束|{}",JSONObject.toJSONString(couponActiveBuyOneFreeOne));
            return new ResponseObject("-1", "该城市活动已结束");
        }

        Integer userId = user.getId();
        //判断是否满足个人领取数量限制
        Integer peopleNumber = 1;
        // 当前用户领取的数量
        Integer userCount = couponActiveReceiveLogService.getBuyOneCount(couponActiveBuyOneFreeOne.getId() ,userId);
        // 判断是否满足优惠券数量限制
        if(userCount >= peopleNumber){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_MAX_ERROR);
        }

        return new ResponseObject("200");
    }

    /**
     * 检查优惠券
     * @param activeRegDto
     * @param user
     * @return
     */
    private boolean checkboolCoupon(ReceiveCouponActiveRegDto activeRegDto, User user){
        Coupon coupon = couponService.selectById(activeRegDto.getActiveId());
        if (Objects.isNull(coupon)) {
            logger.error("买一送一活动不存在|{}", JSONObject.toJSONString(activeRegDto));
            return false;
        }
        if (Objects.isNull(coupon.getShareHash())) {
            logger.error("买一送一该活动无签名，校验失败{}|{}", coupon.getCouponId(),JSONObject.toJSONString(activeRegDto));
            return false;
        }
        if (!coupon.getShareHash().equals(activeRegDto.getVerifySign())) {
            logger.error("买一送一活动签名校验失败|{}", JSONObject.toJSONString(activeRegDto));
            return false;
        }
        boolean checkcoupon = couponKeyService.checkActiveCoupon(coupon, user);
        if (!checkcoupon) {
            return false;
        }
        return true;
    }

    private boolean checkboolBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne){

        Date nowData =new Date();
        //判断活动时间
        if(couponActiveBuyOneFreeOne.getStatTime().getTime()>nowData.getTime()){
            logger.error("该城市活动还未开始|{}",JSONObject.toJSONString(couponActiveBuyOneFreeOne));
            return false;
        }else if(couponActiveBuyOneFreeOne.getEndTime().getTime()<nowData.getTime()){
            logger.error("该城市活动已结束|{}",JSONObject.toJSONString(couponActiveBuyOneFreeOne));
            return false;
        }
        return true;

    }

    /**
     * 校验买一送一
     * @param couponActiveBuyOneFreeOne
     * @param user
     * @return
     */
    private boolean checkboolBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne, User user){
        Date nowData =new Date();
        //判断活动时间
        if(couponActiveBuyOneFreeOne.getStatTime().getTime()>nowData.getTime()){
            logger.error("该城市活动还未开始|{}",JSONObject.toJSONString(couponActiveBuyOneFreeOne));
            return false;
        }else if(couponActiveBuyOneFreeOne.getEndTime().getTime()<nowData.getTime()){
            logger.error("该城市活动已结束|{}",JSONObject.toJSONString(couponActiveBuyOneFreeOne));
            return false;
        }

        Integer userId = user.getId();
        //判断是否满足个人领取数量限制
        Integer peopleNumber = 1;
        // 当前用户领取的数量
        Integer userCount = couponActiveReceiveLogService.getBuyOneCount(couponActiveBuyOneFreeOne.getId() ,userId);
        // 判断是否满足优惠券数量限制
        if(userCount >= peopleNumber){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_MAX_ERROR);
        }

        return true;
    }

    /**
     * 检查优惠券活动和买一送一活动
     * @param couponActiveBuyOneFreeOne
     * @param activeRegDto
     * @param user
     * @return
     */
    private boolean checkboolCouponAndBuyOne(CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne,ReceiveCouponActiveRegDto activeRegDto, User user){
        boolean isok = checkboolCoupon(activeRegDto,user);
        if(isok){
            isok = checkboolBuyOne(couponActiveBuyOneFreeOne,user);
        }
        return isok;
    }
}
