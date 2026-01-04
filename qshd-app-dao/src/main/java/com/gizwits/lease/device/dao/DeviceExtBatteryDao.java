package com.gizwits.lease.device.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  * 电池 Mapper 接口
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
public interface DeviceExtBatteryDao extends BaseMapper<DeviceExtBattery> {

    List<DeviceExtBatteryDto> list(Pageable pageable, @Param("query") DeviceExtBatteryQueryDto queryDto);

    List<DeviceExtBatteryDto> agentList(Pageable pageable, @Param("query") DeviceExtBatteryQueryDto queryDto);

    DeviceExtBatteryDto detail(@Param("sno") String sno);

    List<DeviceExtBatteryDto> getByBarCode(@Param("barCode") String barCode);

    List<DeviceExtBatteryDto> getByBarCodeList(@Param("barCodeList") List<String> barCodeList);

    int setCabinetNull(@Param("snoList") List<String> snoList);

    int deleteSoft(@Param("sno") String sno);

    List<String> selectBatterySnoByName(@Param("name") String name, @Param("offset") int offset, @Param("limit")int limit);

    /**
     * 根据sysUserId获取设备的总数量
     *
     * @return int
     */
    Integer getTotal(@Param("endTime") Date endTime);

    /**
     * 根据参数查询date对应的设备新增数量
     */
    Integer getNewCount(@Param("date") Date date);
}