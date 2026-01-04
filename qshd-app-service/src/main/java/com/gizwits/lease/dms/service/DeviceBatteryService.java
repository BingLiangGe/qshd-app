package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.dms.device.entity.DeviceBattery;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.stat.vo.StatLocationVo;

import java.util.HashMap;
import java.util.List;

public interface DeviceBatteryService extends IService<DeviceBattery> {


    /**
     * 下拉框数据
     * @return
     */
    HashMap<String,Object> dropdownBox();


    /**
     * dms首页数据
     * @param indexDataQueryDto
     * @return
     */
    BatteryStatDataDto getIndexBatteryData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电池分布扇形图
     * @return
     */
    List<BatteryFanChartDto> getBatteryStateDistributionData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电池状态分布折线图
     * @param indexDataQueryDto
     * @return
     */
    List<BatteryStateVo> getBatteryStateDistributionListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电池 地理位置分布图
     * @return
     */
//    List<PositionDto> getBatteryGeographyData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电池 地理分布列表
     * @return
     */
    List<BatteryPositionDto> getBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * sheng 省 电池 地理分布列表
     * @param indexDataQueryDto
     * @return
     */
    List<BatteryPositionDto> getProvinceBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电柜 地理位置分布图
     * @return
     */
    List<GeographyPositionDto> getCabinetGeographyData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电柜 地理分布列表
     * @return
     */
    List<BatteryPositionDto> getCabinetGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 折旧扇形图
     * @return
     */
    List<BatteryFanChartDto> getDepreciation(IndexDataQueryDto indexDataQueryDto);

    /**
     * 电池状态分布折线图
     * @param indexDataQueryDto
     * @return
     */
    List<BatteryStateVo> getFaultBatteryTrendListData(IndexDataQueryDto indexDataQueryDto);

}
