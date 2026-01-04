package com.gizwits.lease.refund.service;

import com.gizwits.lease.refund.entity.RefundLossApplyImg;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 电池丢失找回退款审核，上传的图片 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-07-17
 */
public interface RefundLossApplyImgService extends IService<RefundLossApplyImg> {
    /**
     * 批量更新丢失申请的图片逻辑删除状态
     * @param lossId
     * @param isDelete
     * @return
     */
	boolean updateAllIsdeleteToLossId (Integer lossId,boolean isDelete);
}
