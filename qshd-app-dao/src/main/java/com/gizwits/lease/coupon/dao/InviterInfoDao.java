package com.gizwits.lease.coupon.dao;

import com.gizwits.lease.coupon.entity.InviterInfo;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
public interface InviterInfoDao extends BaseMapper<InviterInfo> {

    BigDecimal getActityRebateMoney(@Param("activityId") Integer activityId, @Param("inviterId") Integer inviterId);

    List<InviterInfo> getInviterInfoORderByInvitationTime(@Param("activityId") Integer activityId, @Param("inviterId") Integer inviterId);

    void setInvalidInfo(@Param("inviterId")Integer inviterId, @Param("couponId")Integer couponId);

    BigDecimal getInviterRebateMoney(@Param("activityId") Integer activityId, @Param("inviterId") Integer inviterId, @Param("rebateNumber")Integer rebateNumber);

    void updateEtractStatusAndExtractId(@Param("activityId") Integer activityId, @Param("inviterId") Integer inviterId, @Param("rebateNumber")Integer rebateNumber, @Param("extractId")Integer extractId);

}