package com.gizwits.lease.listener;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoorDisableLog;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.device.event.DeviceStatusEnum;
import com.gizwits.lease.device.event.DeviceStatusEvt;
import com.gizwits.lease.device.event.EventDeviceStatusChange;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorDisableLogService;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.BoliweiCtrlDoorStateRParamCfgType;
import com.gizwits.lease.enums.DeviceCabinetDoorEnableStatus;
import com.gizwits.lease.enums.OperationRecordType;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.report.entity.DeviceDoorHttpReport;
import com.gizwits.lease.report.even.DeviceDoorHttpReportEvent;
import com.gizwits.lease.report.even.DeviceDoorHttpReportOrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class DeviceDoorHttpReportListener {
	private static Logger logger = LoggerFactory.getLogger("DOOR_LOG");

	@Autowired
	private BoliweiCtrlService boliweiCtrlService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private DeviceExtCabinetDoorService deviceExtCabinetDoorService;
	@Autowired
	private DeviceExtCabinetDoorDisableLogService deviceExtCabinetDoorDisableLogService;


	@Async
	@EventListener({DeviceDoorHttpReportEvent.class})
	public void publishListener(DeviceDoorHttpReportEvent event) {
		try {
			Integer isAuto = SysConfigUtils.get(CommonSystemConfig.class).getAutoForbidCabinet();
			if (isAuto.equals(1)) {
				DeviceDoorHttpReport report = event.getReport();
				Device device = deviceService.getDeviceByMac(report.getMac());
				Integer doorIdx = Integer.parseInt(report.getDoor());
				//查询是否已经禁用，已经禁用则不下发指令
				DeviceExtCabinetDoor extCabinetDoor = deviceExtCabinetDoorService.getDeviceExtCabinetDoor(device.getMac(),doorIdx);
				if(extCabinetDoor.getDoorEnable().equals(0)){

					BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
					//设置禁仓
					List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
					BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
					stateRDoor.setIdx(doorIdx);
					//禁用仓门
					stateRDoor.setStat(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
					doorsList.add(stateRDoor);
					boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());
					boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
					boliweiCtrlDoorStateRParam.setDoors (doorsList);
					this.savaRecord(device,report);

					//下发禁用仓门
					boliweiCtrlService.sendDisenbleCabinetDoors(device,boliweiCtrlDoorStateRParam);
					this.savaDisableLog(device,report);

					// 修改仓门禁用
					extCabinetDoor.setDoorEnable(OperationRecordType.PROHIBIT.getCode());
					extCabinetDoor.setUtime(new Date());
					if(report.getBatteryType().equals(1) && report.getSwitchType().equals(1)){
						extCabinetDoor.setReason("电池和行程开关通讯断开系统禁用仓门");
					}else {
						extCabinetDoor.setReason("电池突变其它故障禁用仓门");
					}
					deviceExtCabinetDoorService.updateDeviceExtCabinetDoor(extCabinetDoor);
					logger.info("{},mac:{},doorId:{}", extCabinetDoor.getReason(), device.getMac(), report.getDoor());
				}



			}
		}catch (Exception ex){
			logger.error("电池突变仓门操作禁用异常");
			logger.error("{}",ex);
		}

	}

    @Async
    @EventListener({DeviceDoorHttpReportOrderEvent.class})
	public void publishListenerByOrder(DeviceDoorHttpReportOrderEvent event){
        try {
            Integer isAuto = SysConfigUtils.get(CommonSystemConfig.class).getAutoForbidCabinet();
            if (isAuto.equals(1)) {
                logger.warn("换电柜-订单流程异常上报|{}",JSONObject.toJSONString(event.getReport()));
                DeviceDoorHttpReport report = event.getReport();
                Device device = deviceService.getDeviceByMac(report.getMac());
                Integer doorIdx = Integer.parseInt(report.getDoor());
                //查询是否已经禁用，已经禁用则不下发指令
                DeviceExtCabinetDoor extCabinetDoor = deviceExtCabinetDoorService.getDeviceExtCabinetDoor(device.getMac(),doorIdx);
                if(extCabinetDoor.getDoorEnable().equals(0)){

                    BoliweiCtrlDoorStateRParam boliweiCtrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
                    //设置禁仓
                    List<BoliweiCtrlDoorStateRParam.Doors> doorsList = new ArrayList<>();
                    BoliweiCtrlDoorStateRParam.Doors stateRDoor = new BoliweiCtrlDoorStateRParam.Doors();
                    stateRDoor.setIdx(doorIdx);
                    //禁用仓门
                    stateRDoor.setStat(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                    doorsList.add(stateRDoor);
                    boliweiCtrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParamCfgType.SET_DOOR.getType());
                    boliweiCtrlDoorStateRParam.setCtrl_type(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                    boliweiCtrlDoorStateRParam.setDoors (doorsList);
                    //订单流程突变禁仓
                    this.savaRecordOrder(device,report);
                    //下发禁用仓门
                    boliweiCtrlService.sendDisenbleCabinetDoors(device,boliweiCtrlDoorStateRParam);

					// 修改仓门禁用
					extCabinetDoor.setDoorEnable(OperationRecordType.PROHIBIT.getCode());
					extCabinetDoor.setUtime(new Date());
					if(Objects.nonNull(report.getInorder())){
						if(report.getInorder().equals(1)) {
							extCabinetDoor.setReason("订单流程系统禁用仓门");
						}else if(report.getBatteryType().equals(1) && report.getSwitchType().equals(1)){
							extCabinetDoor.setReason("电池和行程开关通讯断开系统禁用仓门");
						}else {
							extCabinetDoor.setReason("电池突变其它故障禁用仓门");
						}
					}else{
						if(report.getBatteryType().equals(1) && report.getSwitchType().equals(1)){
							extCabinetDoor.setReason("电池和行程开关通讯断开系统禁用仓门");
						}else {
							extCabinetDoor.setReason("电池突变其它故障禁用仓门");
						}
					}
					deviceExtCabinetDoorService.updateDeviceExtCabinetDoor(extCabinetDoor);
					logger.info("{},mac:{},doorId:{}", extCabinetDoor.getReason(), device.getMac(), report.getDoor());
                }



            }
        }catch (Exception ex){
            logger.error("电池突变仓门订单流程异常操作禁用异常");
            logger.error("{}",ex);
        }
    }
	private void savaRecord(Device device,DeviceDoorHttpReport report){
		Integer doorIdx = Integer.parseInt(report.getDoor());
		//添加操作记录
		OperationRecord operationRecord = new OperationRecord();
		operationRecord.setCtime(new Date());
		operationRecord.setMac(device.getMac());
		operationRecord.setSno(device.getSno());
		/*if(report.getChangeType().equals(1)){
			//CAN通讯从有->无，下发禁用仓门指令
			operationRecord.setReason("CAN通讯断开系统禁用仓门");
		}*/
		if(report.getBatteryType().equals(1) && report.getSwitchType().equals(1)){
			operationRecord.setReason("电池和行程开关通讯断开系统禁用仓门");
		}else {
			operationRecord.setReason("电池突变其它故障禁用仓门");
		}

		operationRecord.setType(OperationRecordType.PROHIBIT.getCode ());
		operationRecord.setName(device.getName());
		operationRecord.setSerial(doorIdx);
		if(Objects.nonNull(report.getBarcode())) {
			operationRecord.setBarCode(report.getBarcode());
		}
		operationRecord.insert();
	}

    private void savaRecordOrder(Device device,DeviceDoorHttpReport report){
        Integer doorIdx = Integer.parseInt(report.getDoor());
        //添加操作记录
        OperationRecord operationRecord = new OperationRecord();
        operationRecord.setCtime(new Date());
        operationRecord.setMac(device.getMac());
        operationRecord.setSno(device.getSno());
        if(Objects.nonNull(report.getInorder())){
            if(report.getInorder().equals(1)) {
                operationRecord.setReason("订单流程系统禁用仓门");
            }else if(report.getBatteryType().equals(1) && report.getSwitchType().equals(1)){
                operationRecord.setReason("电池和行程开关通讯断开系统禁用仓门");
            }else {
                operationRecord.setReason("电池突变其它故障禁用仓门");
            }
        }else{
            if(report.getBatteryType().equals(1) && report.getSwitchType().equals(1)){
                operationRecord.setReason("电池和行程开关通讯断开系统禁用仓门");
            }else {
                operationRecord.setReason("电池突变其它故障禁用仓门");
            }
        }

        operationRecord.setType(OperationRecordType.PROHIBIT.getCode ());
        operationRecord.setName(device.getName());
        operationRecord.setSerial(doorIdx);
        if(Objects.nonNull(report.getBarcode())) {
            operationRecord.setBarCode(report.getBarcode());
        }
        operationRecord.insert();
    }

	private void savaDisableLog(Device device,DeviceDoorHttpReport report){
		try {
			Integer doorIdx = Integer.parseInt(report.getDoor());
			//查询回访记录，不存在就插入电池回访日志记录
			DeviceExtCabinetDoorDisableLog disableLog =deviceExtCabinetDoorDisableLogService.getDeviceExtCabinetDoor(device.getMac(),doorIdx);
			if(Objects.isNull(disableLog)){
				//无记录，就插入
				disableLog = new DeviceExtCabinetDoorDisableLog();
				disableLog.setBarcode(report.getBarcode());
				disableLog.setCabinetMac(device.getMac());
				disableLog.setDoor(doorIdx);
				disableLog.setCtime(new Date());
				disableLog.setUtime(new Date());
				disableLog.setIsDelete(0);
				disableLog.setIsDisable(1);
				disableLog.insert();
			}else {
				disableLog.setUtime(new Date());
				disableLog.updateById();
			}
		}catch (Exception ex){
			logger.error("DeviceDoorHttpReportListener事件错误，保存禁仓回访记录失败，log={}", ex);
		}

	}
}