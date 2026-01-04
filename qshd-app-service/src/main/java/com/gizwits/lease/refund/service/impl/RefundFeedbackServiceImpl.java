package com.gizwits.lease.refund.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.constant.UserWalletUseEnum;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.refund.entity.RefundFeedback;
import com.gizwits.lease.refund.dao.RefundFeedbackDao;
import com.gizwits.lease.refund.entity.RefundReason;
import com.gizwits.lease.refund.service.RefundFeedbackService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.refund.service.RefundReasonService;
import com.gizwits.lease.wallet.dto.RefundDepositeOrderDto;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.entity.UserWalletUseRecord;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletUseRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 退款原因反馈 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-04
 */
@Service
public class RefundFeedbackServiceImpl extends ServiceImpl<RefundFeedbackDao, RefundFeedback> implements RefundFeedbackService {
    private static Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private RefundReasonService refundReasonService;
    @Override
    public void add(RefundDepositeOrderDto dto, UserWalletChargeOrder walletChargeOrder) {
        RefundFeedback feedback = new RefundFeedback();
        feedback.setCtime(new Date());
        feedback.setPayTime(walletChargeOrder.getPayTime());
        feedback.setReasonContext(dto.getReason_context());
        feedback.setUserId(dto.getUserId());
        feedback.setReasonId(dto.getReason_id());
        feedback.setChargeOrderNo(walletChargeOrder.getChargeOrderNo());
        boolean isok =  insert(feedback);
        logger.warn("add退款原因记录：{}",isok);
       /* UserWalletUseRecord userWalletUseRecord = userWalletUseRecordService.selectOne(new EntityWrapper<UserWalletUseRecord>()
                .eq("user_id",dto.getUserId())
                .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                .eq("operation_type", UserWalletUseEnum.REFUND.getCode())
                .orderBy("ctime",false)
                .last("limit 1"));*/
        String reason = "";
        String reasonId = dto.getReason_id();
        if(Objects.nonNull(reasonId) && reasonId != ""){
            List<RefundReason> refundReasons = refundReasonService.selectList(new EntityWrapper<RefundReason>().in("id", reasonId));
            for(RefundReason refundReason : refundReasons){
                reason += refundReason.getReasonName()+",";
            }
        }

        reason += dto.getReason_context();

        walletChargeOrder.setReason(reason);
        userWalletChargeOrderService.updateById(walletChargeOrder);

    }
}
