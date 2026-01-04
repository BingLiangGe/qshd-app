package com.gizwits.lease.device.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.battery.dto.BatteryDoubltLossQueryDto;
import com.gizwits.lease.device.battery.dto.BatteryDoubtLossListDto;
import com.gizwits.lease.device.entity.BatteryDoubtLoss;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 电池疑似丢失记录列表 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-01-22
 */
public interface BatteryDoubtLossDao extends BaseMapper<BatteryDoubtLoss> {

    List<BatteryDoubtLossListDto> listYesterdayUsingOrder(@Param("day") Integer day);

    List<BatteryDoubtLoss> batteryDoubtLossList(Pageable pageable, @Param("query") BatteryDoubltLossQueryDto batteryDoubltLossQueryDto);
}