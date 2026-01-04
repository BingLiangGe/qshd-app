package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.CabinetEnergy;
import com.gizwits.lease.device.entity.dto.CabinetEnergyDto;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author micheal
 * @since 2018-09-20
 */
public interface ICabinetEnergyService extends IService<CabinetEnergy> {

    /**
     * 根据设置的结算日期统计到当前时间的用电量
     * @param startTime
     * @param endTime
     * @return
     */
    Double getSvmDayuse(Date startTime,Date endTime);

    /**
     * 获取柜子的月电量统计
     * @param pageable
     * @return
     */
    Page<CabinetEnergyDto> getMonthlyRecord(Pageable<CabinetEnergyDto> pageable);


    /**
     * 获取柜子的每日用电量
     * @param pageable
     * @return
     */
    Page<CabinetEnergyDto> getDayRecord(Pageable<CabinetEnergyDto> pageable);
	
}
