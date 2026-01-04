package com.gizwits.lease.refund.service.impl;

import com.gizwits.lease.refund.dao.RefundLossApplyDao;
import com.gizwits.lease.refund.entity.RefundLossApply;
import com.gizwits.lease.refund.entity.RefundLossApplyImg;
import com.gizwits.lease.refund.dao.RefundLossApplyImgDao;
import com.gizwits.lease.refund.service.RefundLossApplyImgService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 电池丢失找回退款审核，上传的图片 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-07-17
 */
@Service
public class RefundLossApplyImgServiceImpl extends ServiceImpl<RefundLossApplyImgDao, RefundLossApplyImg> implements RefundLossApplyImgService {

    @Autowired
    private RefundLossApplyDao refundLossApplyDao;

    /**
     * 批量更新丢失申请的图片逻辑删除状态
     *
     * @param lossId
     * @param isDelete
     * @return
     */
    @Override
    public boolean updateAllIsdeleteToLossId(Integer lossId, boolean isDelete) {
        int delete = isDelete ? 1 : 0;
        return refundLossApplyDao.updateAllIsdeleteToLossId(lossId, delete);
    }
}
