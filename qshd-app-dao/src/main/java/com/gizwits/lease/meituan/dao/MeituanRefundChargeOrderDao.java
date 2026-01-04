package com.gizwits.lease.meituan.dao;

import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.refund.dto.RefundDepositListDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
public interface MeituanRefundChargeOrderDao extends BaseMapper<MeituanRefundChargeOrder> {
    /**
     * 查询已提交微信企业付款，返回数量5
     * @param startTime  审批时间范围
     * @param endTime    审批时间范围
     * @param utime      过滤才1小时前更新过的数据
     * @return
     */
    List<MeituanRefundChargeOrder> findlistTo5(@Param("startTime")String startTime,@Param("endTime") String endTime,@Param("utime")String utime);

    /**
     * 查询历史已提交微信企业付款，返回数量5
     * @param utime      过滤才1小时前更新过的数据
     * @return
     */
    List<MeituanRefundChargeOrder> findlistCtimeTo5(@Param("utime")String utime);

    /**
     * 查看个人已申请退款记录
     * @param userId
     * @return
     */
    List<RefundDepositListDto> getApplyOrderList(@Param("userId") Integer userId);

}