package com.gizwits.lease.warning.service.impl;

import com.gizwits.lease.warning.entity.WarningEarlyBatteryInfo;
import com.gizwits.lease.warning.dao.WarningEarlyBatteryInfoDao;
import com.gizwits.lease.warning.service.WarningEarlyBatteryInfoService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 在线电池上报信息 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Slf4j
@Service
public class WarningEarlyBatteryInfoServiceImpl extends ServiceImpl<WarningEarlyBatteryInfoDao, WarningEarlyBatteryInfo> implements WarningEarlyBatteryInfoService {

    /**
     * 保存推送过来的预警日志信息
     *
     * @param batteryInfo
     */
    @Async(value = "threadPoolTaskExecutor")
    @Override
    public void saveEarlyInfo(WarningEarlyBatteryInfo batteryInfo) {
        try {
            insert(batteryInfo);
        } catch (Exception ex) {
            log.error("save预警信息错误");
            ex.printStackTrace();
        }
    }
}
