package com.gizwits.lease.refund.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.lease.refund.entity.RefundReason;
import com.gizwits.lease.refund.dao.RefundReasonDao;
import com.gizwits.lease.refund.service.RefundReasonService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.wallet.dto.RefundDepositeOrderDto;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <p>
 * 退款原因表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-04
 */
@Service
public class RefundReasonServiceImpl extends ServiceImpl<RefundReasonDao, RefundReason> implements RefundReasonService {
    @Override
    public Page<RefundReason> selectPage(Page<RefundReason> page) {
        return super.selectPage(page);
    }

}
