package com.gizwits.lease.refund.dao;

import com.gizwits.lease.refund.entity.RefundLossApply;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
  * 电池丢失找回退款审核 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-07-17
 */
public interface RefundLossApplyDao extends BaseMapper<RefundLossApply> {

    boolean updateAllIsdeleteToLossId (@Param("lossId") Integer lossId,@Param("isDelete") Integer isDelete);
}