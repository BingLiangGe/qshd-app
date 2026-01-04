package com.gizwits.lease.order.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.dto.DeviceAndrCabinetQueryDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.dto.CabinetDoorInfoDto;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.vo.DeviceExtCabinetPositionVo;

import java.util.List;

/**
 * <p>
 * 电池柜详细信息 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-04-17
 */
public interface DeviceExtCabinetService {

    Page<DeviceExtCabinetDto> list(Pageable<DeviceExtCabinetQueryDto> queryDto);

    DeviceExtCabinetDto get(String sno);

    int update(DeviceExtCabinetUpdateDto updateDto);

    List<DeviceExtCabinetPositionDto> findByPosition(DevicePositionQueryDto queryDto);

    DeviceExtCabinetDto getForApp(String sno);

    void checkAvail(String mac, String ctrlType);


    Page<DeviceExtCabinetDto> getAgentCabinetList(DeviceExtCabinetQueryDto queryDto);

    //micheal add 获取android 的电池柜子列表
    Page<Device> getAndroidCabinetPageList( Pageable<DeviceAndrCabinetQueryDto> pageableQueryDto);

    boolean querySimIccid(DeviceSimInfoQueryDto deviceSimInfoQueryDto);

    List<CabinetDoorInfoDto> cabinetDoorCaptureShot(String cabinetMac);

    /**
     * 新封装，返回可借，可还模糊数
     * @param queryDto
     * @return
     */
    List<DeviceExtCabinetPositionVo> getCabinetPosition(DevicePositionQueryDto queryDto);

    /**
     * 更新柜子wifi状态
     * @param dto
     * @return
     */
    Boolean updateWifi(DeviceWifiUpdateDto dto);

}
