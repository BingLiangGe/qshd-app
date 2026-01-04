package com.gizwits.lease.order.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.order.dto.DoorOrderListDto;
import com.gizwits.lease.order.dto.DoorOrderQueryDto;
import com.gizwits.lease.order.dto.OrderBaseListDto;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.order.entity.dto.OrderBaseOccupyDto;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
  * 订单表 Mapper 接口
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
public interface OrderBaseDao extends BaseMapper<OrderBase> {
    OrderBase findByTradeNo(String tradeNo);

    Map<String,Number> findForStatOrder(@Param("sno") String sno, @Param("date") Date date, @Param("status")List<Integer> status);

    List<OrderBase> findByUserIdAndStatus(@Param("userId")Integer userId, @Param("orderStatus")Integer orderStatus);

    /**
     * 查询异常情况订单 比如 异常，支付完成，使用中等情况
     * @param userId
     * @param orderStatus  in 查询
     * @return
     */
    OrderBase findByUserIdAndStatusToErr(@Param("userId")Integer userId, @Param("orderStatus")List<Integer> orderStatus);

    OrderBase findByDeviceIdAndStatus(@Param("deviceId")String deviceId, @Param("orderStatus")Integer orderStatus);

    Integer getOrderCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("fromDate") Date fromDate,@Param("toDate") Date toDate,@Param("status") List<Integer> orderStatus);

    List<OrderBaseListDto> listPage(OrderQueryDto orderQueryDto);

    List<OrderBaseListDto> appListPage(OrderQueryDto orderQueryDto);

    Integer findTotalSize(OrderQueryDto orderQueryDto);

    Integer findAppListTotalSize(OrderQueryDto orderQueryDto);

    List<OrderBase> listReadyForShareBenefitOrder(@Param("lastExecuteTime") Date lastExecuteTime, @Param("sno") String sno);


    Integer countUsingOrderByUserIdAndProductId(@Param("userId")Integer userId, @Param("productId")Integer productId);

    Double appListPaySum(OrderQueryDto orderQueryDto);

    Date earliestOrderTime();

    OrderBase findUsingOrderByUserIdAndProductId(@Param("userId")Integer userId, @Param("productId")Integer productId);

    /**
     *
     * @param orderNo
     * @param refundMoney 需要减少的金额refund=refund-refundMoney
     * @param refundVersion 当前版本号
     * @return
     */
    int addRefundMoney(@Param("orderNo") String orderNo,
                       @Param("refundMoney") BigDecimal refundMoney,
                       @Param("refundVersion") Integer refundVersion);


    int updateAmountByCardDiscount(@Param("orderNo") String orderNo,
                                   @Param("cardId") String cardId,
                                   @Param("cardCode") String cardCode,
                                   @Param("cardDiscount") BigDecimal cardDiscount);

    int updateByRemovingCardDiscount(@Param("orderNo") String orderNo);

    /**
     * 查询设备的最新订单
     * @param orderStatusList 过滤订单状态
     * @param userId 过滤订单用户
     * @param snoList 过滤设备
     * @return
     */
    List<OrderBase> selectDeviceLastOrder(@Param("orderStatusList") List<Integer> orderStatusList, @Param("userId") Integer userId, @Param("snoList") List<String> snoList);

    OrderBase getUsingOrderByCity(@Param("userId") Integer userId,@Param("province") String province,@Param("city") String city);

	List<OrderBatteryBase> getDeviceBatteryList(@Param("orderStatus") Integer orderStatus);

    /**
     * 获得当天已完成订单数量
     * @return
     */
	Integer getOrderDayCount();

    /**
     * 获得某天订单数量
     * @return
     */
    Integer getOrderDayCountByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId, @Param("type") Integer type);

    /**
     * 获得某天有效订单数量
     * @return
     */
    Integer getValidOrderDayCountByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId,  @Param("type") Integer type);

    /**
     * 获得某天无效订单数量
     * @return
     */
    Integer getInvalidOrderDayCountByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId,  @Param("type") Integer type);

    /**
     * 获得所有已完成订单
     * @return
     */
	Integer getOrderAllCount();

    List<OrderBase> listYesterdayUsingOrder(@Param("day") Integer Day);

    /**
     * 占用电池
     * @return
     */
    List<OrderBaseOccupyDto> batteryOccupancyList(Date endDayOfYesterDay);


    List<DoorOrderListDto> getDoorOrderList(DoorOrderQueryDto dto);

    Integer findDoorOrderList(DoorOrderQueryDto dto);

    /**
     * 根据地区查询地区对应得订单数
     * @return
     */
    Integer getOrderByCityCount(@Param("agentId")Integer agentId,@Param("time")String time,@Param("ctime")String ctime);

    /**
     * 本月服务人数
     * @param time 到月的时间串
     * @param agentId 代理商id
     * @param ctime 代理商创建时间
     * @return
     */
    Integer getPeopleCount(@Param("time")String time,@Param("agentId")Integer agentId,@Param("ctime")String ctime);

    OrderBase getFirstUserOrderDeviceMac(Integer userId);

    Integer getCityUseOrder(@Param("city")String city, @Param("userId")Integer userId);

}