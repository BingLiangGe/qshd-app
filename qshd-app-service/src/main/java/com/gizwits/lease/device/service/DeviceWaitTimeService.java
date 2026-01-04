package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.dto.DeviceWaitTimeDto;
import com.gizwits.lease.device.dto.DeviceWaitTimeQueryDto;
import com.gizwits.lease.device.entity.DeviceWaitTime;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-06-18
 */
public interface DeviceWaitTimeService extends IService<DeviceWaitTime> {

    /**
     * 记录柜子电池的等待时间
     * @param sno
     * @param borrowAvail  可借电池数
     */
    void setWaitingTime(String sno,Integer borrowAvail);

    /**
     * 分页接口
     * @param pageable
     * @return
     */
    Page<DeviceWaitTimeDto> getPage(Pageable<DeviceWaitTimeQueryDto> pageable);


    /**
     * 导出列表
     * @param pageable
     * @return
     */
    Page<DeviceWaitTimeDto> getPagExport(Pageable<DeviceWaitTimeQueryDto> pageable);

}
