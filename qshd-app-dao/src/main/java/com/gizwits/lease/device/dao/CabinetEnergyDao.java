package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.CabinetEnergy;
import com.gizwits.lease.device.entity.dto.CabinetEnergyDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author micheal
 * @since 2018-09-20
 */
public interface CabinetEnergyDao extends BaseMapper<CabinetEnergy> {

    /**
     * 根据设置的结算日期统计到当前时间的用电量
     * @param startTime
     * @param endTime
     * @return
     */
    Double getSvmDayuse(@Param("startTime") Date startTime,@Param("endTime") Date endTime);

    /**
     * 获取柜子的月电量统计
     * @param sno
     * @return
     */
    List<CabinetEnergyDto> getMonthlyRecord(@Param("sno") String sno);

    /**
     * 获取柜子的每日用电量
     * @param cabinetEnergyDto
     * @return
     */
    List<CabinetEnergyDto> getDayRecord(CabinetEnergyDto cabinetEnergyDto);


}