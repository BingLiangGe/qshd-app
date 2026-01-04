package com.gizwits.lease.refund.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.lease.refund.entity.RefundReason;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.wallet.dto.RefundDepositeOrderDto;

/**
 * <p>
 * 退款原因表 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-04
 */
public interface RefundReasonService extends IService<RefundReason> {

    @Override
    Page<RefundReason> selectPage(Page<RefundReason> page);

}
