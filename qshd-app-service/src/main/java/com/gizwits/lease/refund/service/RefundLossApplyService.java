package com.gizwits.lease.refund.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.vo.BatteryLossRecordVo;
import com.gizwits.lease.refund.dto.BatteryLossRecordApplyDto;
import com.gizwits.lease.refund.dto.LossAuditDto;
import com.gizwits.lease.refund.entity.RefundLossApply;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.refund.dto.RefundLossApplyQueryDto;

/**
 * <p>
 * 电池丢失找回退款审核 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-07-17
 */
public interface RefundLossApplyService extends IService<RefundLossApply> {
    /**
     * 丢失恢复申请页面请求时候计算
     * @param orderNo
     * @return
     */
    BatteryLossRecordVo lossRecord(String orderNo);
    /**
     * 丢失找回申请
     * @param lossRecordVo
     * @return
     */
    RefundLossApply applyLossRetrieve(BatteryLossRecordApplyDto lossRecordVo);

    /**
     * 审核丢失找回
     * @param lossAuditDto
     * @return
     */
    RefundLossApply lossAuditRetrieve(LossAuditDto lossAuditDto);

    Page<RefundLossApply> applyRetrieveList(Pageable<RefundLossApplyQueryDto> pageable);


}
