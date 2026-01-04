package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.dms.device.dto.CabinetDeviceQueryDto;
import com.gizwits.lease.dms.dto.BatteryPositionDto;
import com.gizwits.lease.dms.dto.CabinetGeographyPositionDto;
import com.gizwits.lease.dms.dto.IndexDataQueryDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 设备表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2017-07-11
 */
public interface DeviceDao extends BaseMapper<Device> {
    /**
     * 根据sysUserId获取设备的总数量
     *
     * @return int
     */
    Integer getTotalBySysUserIdAndIsNotDeleted(@Param("sysUserId") int sysUserId, @Param("productId") Integer productId, @Param("endTime") Date endTime);

    /**
     * 获取设备中存在的所有的sysUserId
     */
    List<Integer> getDiffSysUserId();

    /**
     * 获取device表中不重复的ownerId
     */
    List<Integer> getDiffOwnerId();

    /**
     * 根据sysUserId获取productIdList
     */
    List<Integer> getProductId(@Param("sysUserId") Integer sysUserId);

    /**
     * 获取device中的productId和productKey
     */
    List<Map<String, Object>> getProductIdAndKey();

    Device findByMacAndProductKey(@Param("mac") String mac, @Param("productKey") String productKey);

    /**
     * 根据参数查询date对应的设备新增数量
     */
    Integer getNewCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("date") Date date);

    /**
     * 根据参数查询date对应的设备活跃数量
     */
    Integer getActiveCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("date") Date date);

    /**
     * 根据参数查询date对应的设备订单数量
     */
    Integer getOrderedCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("date") Date date);

    Integer getAlarmCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId);

    Integer getWarnCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId);

    String getSnoByOpenid(@Param("openid") String openid, @Param("status") Integer status);

    /**
     * 未分配投放点的设备
     */
    Integer getDeviceWithoutArea(@Param("ownerId") Integer ownerId, @Param("productId") Integer productId);

    /**
     * 统计在线设备数
     */
    Integer selectOnlineCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId);

    /**
     * 统计已上线过的设备数量
     */
    Integer selectActivatedCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 统计故障设备数
     */
    Integer selectFaultCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("endTime") Date endTime);

    /**
     * 统计报警设备数
     */
    Integer selectAlertCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("endTime") Date endTime);

    int updateActivateStatus(@Param("sno") String sno, @Param("time") Date time);

    List<Map<String,Number>> findProvinceAndCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId);


    List<DeviceDistanceDto> selectByPosition(DevicePositionQueryDto queryDto);

    List<DeviceExtCabinetDto> getCabinetList(Pageable pageable, @Param("query") DeviceExtCabinetQueryDto queryDto);

    DeviceExtCabinetDto getCabinet(String sno);

    int updateCity(@Param("sno")String sno, @Param("province")String province, @Param("city")String city);

	Device selectBySnoAndIncludeDelete(@Param("sno") String sno);

    List<DeviceExtCabinetDto> getAgentCabinetList(Pageable pageable, @Param("query") DeviceExtCabinetQueryDto queryDto);

    /**
     * 总站点
     * @return
     */
    Integer getGeneralSite();

    /**
     * 全部站点
     * @return
     */
    Integer getAllSite();

    /**
     * 全部站点
     * @return
     */
    Integer getDeleteSite();

    /**
     * 总电池
     * @return
     */
    Integer getTotalBattery(String dateStr);

    /**
     * 总电池分组列表
     * @return
     */
    List<DeviceDistanceDto> getTotalBatteryList();

    /**
     *在线站点数
     * @return
     */
    Integer getNumberOfOnlineStations();

    /**
     *离线站点数
     * @return
     */
    Integer getNumberOfOfflineStations();

    /**
     * 根据地区获取未绑定人员的柜子
     * @param cabinetDeviceQueryDto
     * @return
     */
    List<Device> getCabinetDeviceByArea(CabinetDeviceQueryDto cabinetDeviceQueryDto);

    /**
     * 根据柜子Mac，获取设备一些位置等信息
     * @param cabinetMac
     * @return
     */
    DeviceExtCabinetDto getCabinetDeviceInfo(@Param("mac") String cabinetMac);

    /**
     * 根据柜子sno查询柜子的 city
     * @param sno
     * @return
     */
    String getCabinetCityBySno(String sno);

    /**
     * 代理商在线柜子数/柜子总数
     * @param type  null 总柜子数   非null 在线柜子数
     * @return
     */
    Integer getNumberCabinet(@Param("agentId")Integer agentId,@Param("type")String type);

    /**
     * 各城市电柜位置信息
     * @param indexDataQueryDto
     * @return
     */
    List<CabinetGeographyPositionDto> getCabinetGeographyData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 各城市电柜数
     * @param indexDataQueryDto
     * @return
     */
    List<BatteryPositionDto> getCabinetGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 激活电柜总数
     * @param indexDataQueryDto
     * @return
     */
    Integer getActivateCabinetTotal(IndexDataQueryDto indexDataQueryDto);


    List<LatelyDeviceDto> latelyCabinet(LatelyDeviceDto dto);

    void updateExclusiveIsNull(String sno);

}