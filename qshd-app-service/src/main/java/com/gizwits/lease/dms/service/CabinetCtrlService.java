package com.gizwits.lease.dms.service;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.dms.device.protocol.CabinetProtocol;
import com.gizwits.lease.dms.device.protocol.CabinetProtocols;
import com.gizwits.lease.dms.device.protocol.CtrlParam;
import com.gizwits.lease.dms.device.protocol.CtrlParamIndexs;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.service
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-07 16:54
 * @Description: ${Description}
 */
@Service
@Slf4j
public class CabinetCtrlService {

     static Logger logger = LoggerFactory.getLogger("CabinetCtrlService");

    /**
     * 开空仓指令
     * @param deviceCabinet
     * @return
     */
    public static boolean remoteControllerForRemand(Device deviceCabinet, DeviceDto deviceDto){
        CabinetProtocol protocol = new CabinetProtocol(CabinetProtocol.OPEN_DOOR_R);
        protocol.setCtrl_number(deviceDto.getCtrlNumber());
        CtrlParam param = new CtrlParam(deviceDto.getCtrlType());
        param.setSn(deviceCabinet.getSno());
        protocol.setParam(param);
        if(deviceDto != null){
            param.setIndex(deviceDto.getDoor());
        }
        protocol.setTs(System.currentTimeMillis());
        String data = JSONObject.toJSONString(protocol);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data,null);
        log.info("【骑士换电】===用户userid:{}给柜子{}下发开空仓指令success: {}",deviceDto.getUserId(),deviceCabinet.getMac(),success);
        return success;
    }

    /**
     * 批量开仓指令
     * @param deviceCabinet
     * @param deviceDto
     * @return
     */
    public static boolean remoteControllerForRemands(Device deviceCabinet, DeviceDto deviceDto){
        CabinetProtocols protocol = new CabinetProtocols(CabinetProtocol.OPEN_DOOR_R);
        protocol.setCtrl_number(deviceDto.getCtrlNumber());
        CtrlParamIndexs param = new CtrlParamIndexs(deviceDto.getCtrlType());
        param.setSn(deviceCabinet.getSno());
        protocol.setParam(param);
        if(deviceDto != null){
            param.setIndex(deviceDto.getDoors());
        }
        protocol.setTs(System.currentTimeMillis());
        String data = JSONObject.toJSONString(protocol);
        boolean success = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data,null);
        log.info("【骑士换电】===用户userid:{}给柜子{}下发批量开空仓指令success: {}",deviceDto.getUserId(),deviceCabinet.getMac(),success);
        return false;
    }
}
