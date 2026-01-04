package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.device.entity.BatteryLossRecord;
import com.gizwits.lease.device.entity.dto.DeviceLoseQueryDto;
import com.gizwits.lease.device.vo.BatteryLossRecordVo;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.vo.LoseOrderVo;

import java.io.IOException;

/**
 * 电池丢失记录业务逻辑类
 */
public interface BatteryLossRecordService extends IService<BatteryLossRecord> {
    /**
     * 根据订单号查询丢失恢复申请 实时计算的详细
     * @param orderNo
     * @return
     */
    BatteryLossRecordVo selectBatteryLossRecordToOrderNo(String orderNo);

    /**
     * 根据订单获取电池信息 获取 租用人信息 进行电池丢失记录保存
     * 并清除租用用户的押金与租金（当月）
     * @param o
     * @param reason 手动丢失订单的原因
     */
    LoseOrderVo save(OrderBase o, SysUser sysUser,String reason) throws IOException;

    /**
     * 分页查询
     * @param pageable
     * @return
     */
    Page<BatteryLossRecordVo> getPage(Pageable<DeviceLoseQueryDto> pageable);

    /**
     * 计算订单时长
     * @param orderBase
     * @return
     */
    Double getRentalDuration(OrderBase orderBase);
}
