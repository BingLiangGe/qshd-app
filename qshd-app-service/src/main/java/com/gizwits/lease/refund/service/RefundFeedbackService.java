package com.gizwits.lease.refund.service;

import com.gizwits.lease.refund.entity.RefundFeedback;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.wallet.dto.RefundDepositeOrderDto;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

/**
 * <p>
 * 退款原因反馈 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-04
 */
public interface RefundFeedbackService extends IService<RefundFeedback> {

    void add(RefundDepositeOrderDto dto,UserWalletChargeOrder walletChargeOrder);
}
