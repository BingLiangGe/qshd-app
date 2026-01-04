package com.gizwits.lease.dms.dao;


import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dms.device.dto.BatteryForQueryDto;
import com.gizwits.lease.dms.device.dto.UnableToReadSnCabinetListDto;
import com.gizwits.lease.dms.device.dto.UnableToReadSnQueryDto;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.stat.vo.StatLocationVo;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * dms电池设备表 Mapper 接口
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
public interface DmsBatteryMapper extends BaseMapper<DmsBattery> {


    /**
     *
     * @param batteryForQueryDto
     * @return
     */
    List<BatteryListDto> getPageList(BatteryForQueryDto batteryForQueryDto);

    int getPageListSize(BatteryForQueryDto batteryForQueryDto);

    List<BatteryListDto> findCodeByNull(BatteryListDto batteryListDto);

    /**
     * 获取不在订单中的电池
     * @return
     */
    List<DmsBattery> getNotInOrderBattery();

    /**
     * 电柜中有效时间大于10分钟，小于3天，活跃电池
     * @return
     */
    Integer getActiveTime(IndexDataQueryDto indexDataQueryDto);

    List<String> getCity();

    /**
     * 电池坐标
     * @return
     */
    List<PositionDto> getBatteryGeographyData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 各 市的电池数
     * @param indexDataQueryDto
     * @return
     */
    List<BatteryPositionDto> getBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 各省的电池数
     * @param indexDataQueryDto
     * @return
     */
    List<BatteryPositionDto> getProvinceBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 返回 禁用仓柜中电池、返修电池
     *（故障电池数 = 禁用仓门柜子电池 + 返修电池）
     * @param indexDataQueryDto
     * @return
     */
    List<Integer> getFault(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电池折旧 电池剩余寿命对应得时长
     * @param indexDataQueryDto
     * @return
     */
    List<DepreciationBatteryDto> getDepreciation(IndexDataQueryDto indexDataQueryDto);

    /**
     * 获取所有4814电池
     * @return
     */
    List<DmsBattery> battery14();

}
