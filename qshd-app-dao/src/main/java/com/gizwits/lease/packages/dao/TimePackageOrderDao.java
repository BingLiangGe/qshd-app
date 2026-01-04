package com.gizwits.lease.packages.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  * 包时套餐订单 Mapper 接口
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
public interface TimePackageOrderDao extends BaseMapper<TimePackageOrder> {

    TimePackageOrder getUserTimePackgeOrderOne(@Param("userID") Integer userID, @Param("status") Integer status, @Param("city") String city, @Param("province") String province);

    List<TimePackageOrderDto> list(Pageable pageable, TimePackageOrderQueryDto queryDto);
    List<TimePackageOrderDto> getAgentTimePkgOrderList(Pageable pageable, TimePackageOrderQueryDto queryDto);

    //批量修改过期的月卡
    void updataExpiredPackage();
    /**
     * 获取单柜子的有效月卡的用户数据
     * @auth:micheal.chen
     * @param CabinetSno
     * @return
     */
    Integer getCabinetValidUserCount(String CabinetSno);

    /**
     * 获取所有柜子的有效的用户数列表
     * @return
     */
    List<TimePackageOrderStatDto> getAllCabinetValidUserCountList();

    /**
     * 获取所有柜子的绑定的用户数据列表包括月卡过期和没有过期的
     * @return
     */
    List<TimePackageOrderStatDto> getCabinetAllUserCount();


    /**
     *
     * @return
     */
    Integer getTotalRent();

    /**
     *
     * @return
     */
    Integer getTotalRentByCityAndMerchantId(@Param("city") String city, @Param("merchantId") Integer merchantId,  @Param("type") Integer type);

    /**
     * 今日新增租金用户数
     * @return
     */
    Integer getRentIncreaseToday();
    /**
     * 查询每个用户的月卡数
     * @return
     */
    List<Integer> getTimePackageOrderCount();

    List<Integer> getUserId();

    /**
     * 取月卡用户信息分页（连续月卡用户基础数据）
     * @return
     */
    List<ContinuityUserPackageDto> getUserCountUse(Pageable pageable, ContinuityUserPackageQueryDto queryDto);

    /**
     * 已退款月卡分页
     * @param pageable
     * @param continuityUserPackageQueryDto
     * @return
     */
    List<TimePackageRetiredDto> retiredTimePackageOrderPage(Pageable pageable,TimePackageRetiredQueryDto continuityUserPackageQueryDto);

    /**
     * 小程序查询有效月卡列表
     * @param userId
     * @param city
     * @return
     */
    List<TimePackageOrderList> getValidTimePackageOrderList(@Param("userId")Integer userId,@Param("city")String city);

    /**
     * 小程序查询失效月卡列表
     * @param userId
     * @param city
     * @return
     */
    List<TimePackageOrderList> getInvalidTimePackageOrderList(@Param("userId")Integer userId,@Param("city")String city);

    /**
     * 根据省、市查询有月卡/押金用户id
     * @param city
     * @param province
     * @return
     */
    List<Integer> getUserIdByCity(@Param("city") String city, @Param("province") String province);


    /** 代理商当天缴费人数（不包括退租）
     * @param time 到天时间串
     * @return
     */
    Integer getTimePackageOrderByCityCount(@Param("time") String time, @Param("agentId")Integer agentId);

    /** 代理商当天退租人数
     * @param time 到天时间串
     * @return
     */
    Integer getRefundCount(@Param("time") String time, @Param("agentId")Integer agentId);

    /**
     * 获取地区每月/每天 支付、退款总额
     * @param city
     * @param province
     * @param time
     * @return
     */

    TimePackageDto getSumFeeByCityAndTime(@Param("city") String city, @Param("province") String province,@Param("time") String time,@Param("ctime")String ctime);


    TimePackageOrder getTimePackageOrder(@Param("userId")Integer userId, @Param("startTime")Date startTime, @Param("endTime")Date endTime);

}