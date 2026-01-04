package com.gizwits.lease.coupon.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.InviterDetail;
import com.gizwits.lease.coupon.dto.InviterInfoData;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.baomidou.mybatisplus.service.IService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  老带新优惠券 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
public interface InviterInfoService extends IService<InviterInfo> {

    /**
     * 老带新优惠券逻辑处理，并绑定用户信息
     * @param oldUserId
     * @return
     */
    boolean saveInviterInfo(Integer oldUserId);

    /**
     * 根据 被邀请人id 查询绑定记录
     * @param inviteeId  被邀请人id
     * @return
     */
    InviterInfo getInviterInfo(Integer inviteeId);

    /**
     * 查询邀请人的绑定信息
     * @return
     */
    List<InviterInfo> getInviterInfoList(Integer inviterId);

    /**
     * 查询购买月卡页面老带新老的用户名
     * @return
     */
    InviterInfoData getOldUser();

    /***
     * 获取邀请已邀请人数、邀请人名称
     * @return
     */
    HashMap<String, Objects> getCountUser();

    /**
     * 邀请详情分页
     *  1 已邀请 2 已缴费 3 已返券 4 已失效
     * @param pageable
     * @return
     */
    Page<InviterDetail> getInviterDetails(Pageable<Integer> pageable);

    /**
     * 邀请详情数量
     *  1 已邀请 2 已缴费 3 已返券 4 已失效
     * @return
     */
    List<JSONObject> getInviterDetailsCount();

    /**
     * 查询单个活动的返利
     * @param activityId
     * @param stationUserId
     * @return
     */
    BigDecimal getRebateMoney(Integer activityId,Integer stationUserId);


    /**
     * 查询邀请人id、活动id查询未返利邀请
     * @return
     */
    List<InviterInfo> getInviterInfoByInviterIdAndActivityId(Integer inviterId,Integer activityId);

    /**
     * 查询邀请人id、活动id倒叙查询绑定返利信息
     * @return
     */
    List<InviterInfo> getInviterInfoORderByInvitationTime(Integer inviterId,Integer activityId);

    /**
     * 设置邀请他关系失效
     * @param inviterId
     * @param couponId
     */
    void setInvalidInfo(Integer inviterId, Integer couponId);

    /**
     * 取未站长单个活动 单批次返利  以满足返利条件 为提现的金额 的金额
     * @param activityId
     * @param stationUserId
     * @return
     */
    BigDecimal getInviterRebateMoney(Integer activityId, Integer stationUserId, Integer rebateNumber);

    /**
     * 修改邀请为已返利
     * @param activityId   活动id
     * @param stationUserId  站长id
     * @param rebateNumber  返利次数
     * @param extractId   提现id
     */
    void updateEtractStatus(Integer activityId, Integer stationUserId, Integer rebateNumber, Integer extractId);

    /**
     * 老带新优惠券逻辑处理，并绑定用户信息
     * @param oldUserId
     * @param newUserId
     * @return
     */
    boolean saveInviterInfo(Integer oldUserId,Integer newUserId);

    /**
     * set 活动id  （站长、老带新）
     * @param inviterInfo
     */
    void setActivityId(InviterInfo inviterInfo);

}
