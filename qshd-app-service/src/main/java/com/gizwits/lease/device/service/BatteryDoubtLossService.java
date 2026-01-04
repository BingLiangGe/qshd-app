package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.battery.dto.BatteryDoubltLossQueryDto;
import com.gizwits.lease.device.entity.BatteryDoubtLoss;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 电池疑似丢失记录列表 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-01-22
 */
public interface BatteryDoubtLossService extends IService<BatteryDoubtLoss> {
    /**
     * 电池疑似丢失分页列表
     *
     * @param pageable
     * @return
     */
    Page<BatteryDoubtLoss> batteryDoubtLossList(Pageable<BatteryDoubltLossQueryDto> pageable);
}
