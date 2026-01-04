package com.gizwits.lease.device.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.CommonEventPublisherUtils;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceErrorBatteryLog;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceErrorBatteryLogService;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.IDeviceStatusLogService;
import com.gizwits.lease.dms.enums.BatterySourceEnums;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.enums.BarsnOperation;
import com.gizwits.lease.enums.BatteryLogNode;
import com.gizwits.lease.enums.BatteryLogType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.report.dto.*;
import com.gizwits.lease.report.entity.DeviceDoorHttpReport;
import com.gizwits.lease.report.entity.DeviceHttpReport;
import com.gizwits.lease.report.even.DeviceDoorHttpReportEvent;
import com.gizwits.lease.report.even.DeviceDoorHttpReportOrderEvent;
import com.gizwits.lease.report.service.DeviceDoorHttpReportService;
import com.gizwits.lease.report.service.DeviceHttpReportService;
import com.gizwits.lease.util.BatteryLogUtil;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.google.gson.Gson;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

/**
 * 设备HTTP上报
 * 
 * @author fuzball
 *
 */
@Api(description = "设备HTTP上报")
@RestController
@RequestMapping(value = "/app/resport")
public class DeviceRsportController extends BaseController {
	@Autowired
    IDeviceStatusLogService deviceStatusLogService;
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private BatteryLogUtil batteryLogUtil;

	@Autowired
	private DeviceService deviceService;

	@Autowired
	BoliweiCtrlService boliweiCtrlService;

	@Autowired
	DeviceExtCabinetDoorService deviceExtCabinetDoorService;

	@Autowired
    private DeviceDoorHttpReportService deviceDoorHttpReportService;
    @Autowired
    private DeviceErrorBatteryLogService deviceErrorBatteryLogService;
	@Autowired
	private DeviceHttpReportService reportService;
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@RequestMapping(value = "/remandBattery", method = { RequestMethod.POST })
	@ApiOperation(value = "归还电池上报", httpMethod = "POST", notes = "归还电池上报记录")
	public ResponseObject remandBattery(@RequestBody @Valid RequestObject<DeviceHttpReportDto> requestObject) {
        DeviceHttpReportDto dto = requestObject.getData();
        DeviceHttpReport report = reportService.selectByBarcode(dto.getBarcode());
        /*if(ObjectUtils.isNullOrEmpty(report)){
            report = reportService.selectByCabinetDoor(dto.getCabinetMac(),dto.getCabinetDoors());
        }*/
        if(ObjectUtils.isNullOrEmpty(report)){
            //没有就插入一条
            report = new DeviceHttpReport();
            report.setBarcode(dto.getBarcode());
            report.setCtime(new Date());
            report.setCabinetDoors(dto.getCabinetDoors());
            report.setCabinetMac(dto.getCabinetMac().toLowerCase());
            report.setType(1);
            report.setStatus("已归还");
            if(!reportService.insert(report)){
                LeaseException.throwSystemException(LeaseExceEnums.REPORT_REMAND_BATTERY_INSERT_ERROR);
            }
        }else{
            report.setBarcode(dto.getBarcode());
            report.setUtime(new Date());
            report.setCabinetDoors(dto.getCabinetDoors());
            report.setCabinetMac(dto.getCabinetMac().toLowerCase());
            report.setType(1);
            report.setStatus("已归还");
            if(!reportService.updateById(report)){
                LeaseException.throwSystemException(LeaseExceEnums.REPORT_REMAND_BATTERY_INSERT_ERROR);
            }
        }
        // 根据柜子mac 获得sno
//        Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("mac",report.getCabinetMac()));

        // 记录归还上报电池记录
//        Map<String,Object> map = new HashMap<>();
//        map.put("cabinetSno",device.getSno());
//        map.put("cabinetName",device.getName());
//        map.put("doorNumber",report.getCabinetDoors());
//        map.put("node", BatteryLogNode.RETURN_ELECTRICITY.getCode());
//        map.put("barCode",report.getBarcode());
//        BatteryLogUtil.createBatteryLog(BatteryLogType.BATTERY_RETURN.getCode(),map);


        return success();
	}
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/borrowBattery", method = { RequestMethod.POST })
    @ApiOperation(value = "借出电池上报", httpMethod = "POST", notes = "借出电池上报记录")
    public ResponseObject borrowBattery(@RequestBody @Valid RequestObject<DeviceHttpReportDto> requestObject) {
        DeviceHttpReportDto dto = requestObject.getData();
        DeviceHttpReport report = reportService.selectByBarcode(dto.getBarcode());
        /*if(ObjectUtils.isNullOrEmpty(report)){
            report = reportService.selectByCabinetDoor(dto.getCabinetMac(),dto.getCabinetDoors());
        }*/
        if(ObjectUtils.isNullOrEmpty(report)){
            //没有就插入一条
            report = new DeviceHttpReport();
            report.setBarcode(dto.getBarcode());
            report.setCtime(new Date());
            report.setCabinetDoors(dto.getCabinetDoors());
            report.setCabinetMac(dto.getCabinetMac().toLowerCase());
            report.setType(2);
            report.setStatus("已借出");
            if(!reportService.insert(report)){
                LeaseException.throwSystemException(LeaseExceEnums.REPORT_REMAND_BATTERY_INSERT_ERROR);
            }
        }else{
            report.setBarcode(dto.getBarcode());
            report.setUtime(new Date());
            report.setCabinetDoors(dto.getCabinetDoors());
            report.setCabinetMac(dto.getCabinetMac().toLowerCase());
            report.setType(2);
            report.setStatus("已借出");
            if(!reportService.updateById(report)){
                LeaseException.throwSystemException(LeaseExceEnums.REPORT_REMAND_BATTERY_INSERT_ERROR);
            }
        }

        // 根据柜子mac 获得sno
        Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("mac",report.getCabinetMac()));

        // 记录归还上报电池记录
//        Map<String,Object> map = new HashMap<>();
//        map.put("cabinetSno",device.getSno());
//        map.put("cabinetName",device.getName());
//        map.put("doorNumber",report.getCabinetDoors());
//        map.put("node", BatteryLogNode.BORROW_ELECTRICITY.getCode());
//        map.put("barCode",report.getBarcode());
//        map.put("user_id",)
//        BatteryLogUtil.createBatteryLog(BatteryLogType.BORROW_BATTERY.getCode(),map);

        return success();
    }
    @RequestMapping(value = "/timingCabinet", method = { RequestMethod.POST })
    @ApiOperation(value = "柜子定时上报", httpMethod = "POST", notes = "柜子定时上报")
    public ResponseObject timingCabinet(@RequestBody @Valid RequestObject<DeviceHttpReportListDto> requestObject) {
        DeviceHttpReportListDto dto = requestObject.getData();
        logger.info ("柜子电池打卡定时上报:"+dto.toString ());
        if(dto.getCabinet() != null){
            String CabinetMac = dto.getCabinetMac().toLowerCase();
            List<DeviceCabinetDto> dtos = dto.getCabinet();
            Device device = deviceService.getDeviceByMac (CabinetMac);
            if (Objects.isNull (device)){
                logger.error ("电柜设备{}不存在:",CabinetMac);
                LeaseException.throwSystemException (LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
            }
            List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<>();
            for(DeviceCabinetDto listDto:dtos){
                DeviceHttpReport report = reportService.selectByBarcode(listDto.getBarcode());
                /*if(ObjectUtils.isNullOrEmpty(report)){
                    report = reportService.selectByCabinetDoor(CabinetMac,listDto.getDoors());
                }*/

                if(ObjectUtils.isNullOrEmpty(report)){
                    //没有就插入一条
                    report = new DeviceHttpReport();
                    report.setBarcode(listDto.getBarcode());
                    report.setCtime(new Date());
                    report.setCabinetDoors(listDto.getDoors());
                    report.setCabinetMac(CabinetMac);
                    report.setType(1);
                    report.setStatus("在柜子中");
                    if(!reportService.insert(report)){
                        LeaseException.throwSystemException(LeaseExceEnums.REPORT_REMAND_BATTERY_INSERT_ERROR);
                    }
                }else{
                    report.setBarcode(listDto.getBarcode());
                    report.setUtime(new Date());
                    report.setCabinetDoors(listDto.getDoors());
                    report.setCabinetMac(CabinetMac);
                    report.setType(1);
                    report.setStatus("在柜子中");
                    if(!reportService.updateById(report)){
                        LeaseException.throwSystemException(LeaseExceEnums.REPORT_REMAND_BATTERY_INSERT_ERROR);
                    }
                }


                BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto();
                if (StringUtils.isEmpty(listDto.getBarcode())){
                    batteryUpdateDto.setBarCode("--");
                }else{
                    batteryUpdateDto.setBarCode(listDto.getBarcode());
                }
                String doorStr =listDto.getDoors();
                Integer door=-1;
                if (StringUtils.isEmpty(doorStr)||"null".equals(doorStr)){
                   logger.error("电池打开定时上报的柜门异常="+doorStr);
                }else{
                    door = Integer.valueOf(doorStr);
                }

                batteryUpdateDto.setCabinetIndex(door);
                batteryUpdateDto.setOrderNo("--");
                batteryUpdateDto.setRemark("电柜定时上报");
                batteryUpdateDto.setBatteryStatus(BatteryStatus.SERVICE_CABINET.getCode());
                batteryUpdateDto.setSource(BatterySourceEnums.CABINET_REPORT.getCode());
                mBatUpdateDtoList.add(batteryUpdateDto);



                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor ();
                deviceExtCabinetDoor.setMac (CabinetMac);
                deviceExtCabinetDoor.setSerial (door);
                deviceExtCabinetDoor.setName (device.getName ());
                deviceExtCabinetDoor.setBarSn (listDto.getBarcode ());
                deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.TIMING_CABINET_SOURCE.getDesc ());
                deviceExtCabinetDoor.setElectricity (0);
                deviceExtCabinetDoor.setIsDeleted (DeleteStatus.NOT_DELETED.getCode ());
                deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo (deviceExtCabinetDoor);

                // 柜子打卡上报添加电池日志log
                Map<String,Object> map = new HashMap<>();
                map.put("cabinet_sno",device.getSno());
                map.put("cabinetName",device.getName());
                map.put("doorNumber",report.getCabinetDoors());
                map.put("node", BatteryLogNode.CABINET_REPORT.getCode());
                map.put("barCode",report.getBarcode());
                batteryLogUtil.createBatteryLog(BatteryLogType.CABINET_REPORT.getCode(),map);
            }
            CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto();
            cabinetReportBatDto.setCabinetMac(CabinetMac);
            cabinetReportBatDto.setBatteryUpdateDtoList(mBatUpdateDtoList);
            boliweiCtrlService.commintBatteryWarehouse(cabinetReportBatDto);


        }

        return success();
    }


    @RequestMapping(value = "/OfflineOperationBar", method = { RequestMethod.POST })
    @ApiOperation(value = "线下密码操作柜子出电池和进电池记录 ", httpMethod = "POST", notes = "线下密码操作柜子出电池和进电池记录 inOrOutType; // 0 取出，1 放入")
    public ResponseObject cabinetBatteryChangeRecord(@RequestBody @Valid RequestObject<String> requestObject) {
        if ("qshd".equals (requestObject.getAppKey ())){
            String result = AesCBCEncryptUtils.decrypt (AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR,requestObject.getData());
           logger.info ("线下密码操作柜子出电池和进电池记录"+result);
            OfflineOperationBatteryListDto dto = new Gson ().fromJson (result,OfflineOperationBatteryListDto.class);
            if (Objects.isNull (dto)){
                LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERROR);
            }
            reportService.saveDynamicChangeBatteryInfo (dto);
        }else{
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERROR);
        }


        return  success ();
    }

    @RequestMapping(value = "/doorLog", method = { RequestMethod.POST })
    @ApiOperation(value = "柜子仓门日志上报", httpMethod = "POST", notes = "柜子仓门日志上报")
    public ResponseObject doorLog(@RequestBody @Valid RequestObject<DeviceDoorHttpReportDto> requestObject) {
        try {
            DeviceDoorHttpReportDto dto = requestObject.getData();
            String mac = dto.getMac();
            Device device = deviceService.getDeviceByMac(mac);
            if (Objects.isNull(device)) {
                logger.error("单元仓日志上报，电柜设备{}不存在:", mac);
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
            }
            String door = dto.getDoor();
            //查询设备禁用状态
            DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorService.getDeviceExtCabinetDoor(mac, Integer.valueOf(door));
            DeviceDoorHttpReport report = new DeviceDoorHttpReport();
            Date nowDate = new Date();
            report.setMac(mac);
            report.setDoor(door);
            report.setBarcode(dto.getBarcode());
            report.setChangeType((Integer) dto.getChangeType());
            report.setBatteryType((Integer)dto.getBatteryType());
            report.setConnectType((Integer)dto.getConnectType());
            report.setSwitchType((Integer)dto.getSwitchType());
            report.setCtime(nowDate);
            report.setUtime(nowDate);
            report.setDoorType((Integer)dto.getDoorType());
            if(Objects.nonNull(dto.getVer())){
                report.setDoorVer(dto.getVer());
            }
            if(Objects.nonNull(dto.getInorder())){
                report.setInorder(dto.getInorder());
            }
            if(Objects.nonNull(dto.getOrderNo())){
                report.setOrderNo(dto.getOrderNo());
            }
            if (Objects.nonNull(deviceExtCabinetDoor)) {
                report.setDoorEnable(deviceExtCabinetDoor.getDoorEnable());
                report.setName(deviceExtCabinetDoor.getName());
            }
            deviceDoorHttpReportService.insert(report);
            if(Objects.nonNull(dto.getInorder())){
                if(report.getInorder().equals(1)) {
                    //订单流程异常
                    CommonEventPublisherUtils.publishEvent(new DeviceDoorHttpReportOrderEvent("DeviceDoorHttpReport", report));
                }else if (report.getBatteryType().equals(1) && report.getSwitchType().equals(1)) {
                    //电池通讯从有->无，行程开关从有->无
                    CommonEventPublisherUtils.publishEvent(new DeviceDoorHttpReportEvent("DeviceDoorHttpReport", report));
                }
            }else{
                if (report.getBatteryType().equals(1) && report.getSwitchType().equals(1)) {
                    //电池通讯从有->无，行程开关从有->无
                    CommonEventPublisherUtils.publishEvent(new DeviceDoorHttpReportEvent("DeviceDoorHttpReport", report));
                }
            }

        }catch (Exception ex){
            logger.error("单元仓日志上报异常：{}",ex);
        }
        return success ();
    }

    @RequestMapping(value = "/errorBarcode", method = { RequestMethod.POST })
    @ApiOperation(value = "错误乱码条码上报", httpMethod = "POST", notes = "错误乱码条码上报")
    public ResponseObject errorBattery(@RequestBody @Valid RequestObject<DeviceDoorHttpErrorDto> requestObject) {
        try {
            logger.error("错误乱码条码上报{}", JSONObject.toJSONString(requestObject));
            DeviceDoorHttpErrorDto dto = requestObject.getData();

            DeviceErrorBatteryLog errorBatteryLog = new DeviceErrorBatteryLog();
            errorBatteryLog.setCtime(new Date());
            errorBatteryLog.setBarcode(dto.getBarcode());
            errorBatteryLog.setMac(dto.getMac());
            errorBatteryLog.setDoor(dto.getDoor());
            errorBatteryLog.setData(JSONObject.toJSONString(dto.getData()));

            deviceErrorBatteryLogService.insert(errorBatteryLog);
        }catch (Exception ex){
            logger.error("错误乱码条码上报异常：{}",ex);
        }
        return success ();
    }
}
