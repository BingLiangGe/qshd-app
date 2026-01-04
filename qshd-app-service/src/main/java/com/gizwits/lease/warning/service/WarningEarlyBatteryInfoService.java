package com.gizwits.lease.warning.service;

import com.gizwits.lease.warning.entity.WarningEarlyBatteryInfo;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 在线电池上报信息 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public interface WarningEarlyBatteryInfoService extends IService<WarningEarlyBatteryInfo> {
    /**
     * 保存推送过来的预警日志信息
     *
     * @param batteryInfo
     */
    void saveEarlyInfo(WarningEarlyBatteryInfo batteryInfo);
}
