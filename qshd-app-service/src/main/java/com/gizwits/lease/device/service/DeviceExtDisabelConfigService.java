package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.device.entity.DeviceExtDisabelConfig;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.device.entity.dto.DeviceExtDisabelAddDto;
import com.gizwits.lease.device.entity.dto.DeviceExtDisableconfigQueryDto;

/**
 * <p>
 * 后台配置自动禁仓条码列表 服务类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-15
 */
public interface DeviceExtDisabelConfigService extends IService<DeviceExtDisabelConfig> {
    /**
     * 获取列表
     * @param pageable
     * @return
     */
    Page<DeviceExtDisabelConfig> getPage(Pageable<DeviceExtDisableconfigQueryDto> pageable);
    /**
     * 查询后台配置的需禁仓条码
     * @param barcode
     * @return
     */
    DeviceExtDisabelConfig getBarCode(String barcode);

    /**
     * 添加禁仓电池
     * @param addDto
     * @param sysUser
     * @return
     */
    DeviceExtDisabelConfig addDisableBattery(DeviceExtDisabelAddDto addDto, SysUser sysUser);

    /**
     * 删除禁仓电池条码
     * @param id
     * @return
     */
    boolean delDisableBattery(Integer id);
}
