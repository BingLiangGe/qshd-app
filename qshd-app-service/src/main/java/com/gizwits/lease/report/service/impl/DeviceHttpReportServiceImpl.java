package com.gizwits.lease.report.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.enums.BatterySourceEnums;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.report.dto.DeviceHttpReportDto;
import com.gizwits.lease.enums.BarsnOperation;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.report.dto.OfflineOperationBatteryInfotDto;
import com.gizwits.lease.report.dto.OfflineOperationBatteryListDto;
import com.gizwits.lease.report.entity.DeviceHttpReport;
import com.gizwits.lease.report.dao.DeviceHttpReportDao;
import com.gizwits.lease.report.service.DeviceHttpReportService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 电池设备HTTP上报 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */
@Service
public class DeviceHttpReportServiceImpl extends ServiceImpl<DeviceHttpReportDao, DeviceHttpReport> implements DeviceHttpReportService {

    @Autowired
    private DeviceHttpReportDao deviceHttpReportDao;

    @Autowired
    DeviceService deviceService;

    @Autowired
    BoliweiCtrlService boliweiCtrlService;

    @Autowired
    DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    Logger logger = LoggerFactory.getLogger (DeviceHttpReportServiceImpl.class);

    /**
     * 查找今日电池数据
     * @param barcode
     * @return
     */
    @Override
    public DeviceHttpReport selectByBarcode(String barcode) {
        Calendar fromDate = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String startTime = sdf.format(fromDate.getTime());

        EntityWrapper<DeviceHttpReport> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("barcode",barcode).like("ctime",startTime);
        DeviceHttpReport report = selectOne(entityWrapper);
        return report;
    }

    @Override
    public DeviceHttpReport selectByCabinetDoor(String mac, String door) {
        Calendar fromDate = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String startTime = sdf.format(fromDate.getTime());

        EntityWrapper<DeviceHttpReport> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac", mac).eq("cabinet_doors", door).like("ctime", startTime);
        DeviceHttpReport report = selectOne(entityWrapper);
        return report;
    }

    @Override
    public void saveDynamicChangeBatteryInfo(OfflineOperationBatteryListDto batteryListDto) {
        String cabinetMac = batteryListDto.getCabinetMac ( ).toLowerCase ( );
        Device cabinetDevice = deviceService.getDeviceByMac (cabinetMac);
        if (Objects.isNull (cabinetDevice)) {
            logger.error ("电柜设备不存在:" + cabinetMac);
            LeaseException.throwSystemException (LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
        }
        List<BatteryUpdateDto> mBatUpdateDtoList = new ArrayList<> ( );
        List<OfflineOperationBatteryInfotDto> batteryInfotDtoList = batteryListDto.getBatteryInfo ( );
        for (int i = 0; i < batteryInfotDtoList.size ( ); i++) {
            OfflineOperationBatteryInfotDto batteryInfotDto = batteryInfotDtoList.get (i);

            String barSn = batteryInfotDto.getBarSn ( );
            Integer inOutType = batteryInfotDto.getInOrOutType ( );    //inOrOutType; // 0 取出，1 放入
            Integer inOutCode = batteryInfotDto.getInOrOutCode ( );    //OrderAbnormalReason.java
            Integer doorNo = batteryInfotDto.getDoorNo ( );
            String password = batteryInfotDto.getPassword ( );
            Date nowDate = new Date ( );
            String remark = "";


            DeviceHttpReport reportBatteryInfo = new DeviceHttpReport ( );
            reportBatteryInfo.setBarcode (barSn);
            reportBatteryInfo.setCabinetDoors (String.valueOf (doorNo));
            reportBatteryInfo.setCabinetMac (cabinetMac);

            DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor ();
            deviceExtCabinetDoor.setMac (cabinetMac);
            deviceExtCabinetDoor.setSerial (doorNo);
            deviceExtCabinetDoor.setName (cabinetDevice.getName ());

            if (OfflineOperationBatteryInfotDto.OfflineOperationBatteryInfotDtoInType.equals (inOutType)) {
                if (OrderAbnormalReason.SUCCESS_REMAND.getCode ().equals (inOutCode)||OrderAbnormalReason.RETURN_BATTERY_SUCCESS_NOT_CLOSE_DOOR.getCode ().equals (inOutCode)){
                    reportBatteryInfo.setType (1);  //1、在柜子 2、不在柜子
                    remark = "通过密码:" + password + "放入柜子中";

                    if (StringUtils.isEmpty (barSn)||"null".equals (barSn)){
                        deviceExtCabinetDoor.setBarSn ("无法读取到电池条码");
                    }else{
                        deviceExtCabinetDoor.setBarSn (barSn);
                    }
                    deviceExtCabinetDoor.setElectricity (batteryInfotDto.getBar_electricity ());
                    deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.PASSWORD_CABINET_SOURCE.getDesc ()+password);
                }else{
                    logger.error ("密码{}操作,电池{}未放入柜子中",password,barSn);
                    continue;
                }

            } else {
                if (OrderAbnormalReason.SUCCESS_BORROW.getCode ().equals (inOutCode)||OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR.getCode ().equals (inOutCode)){
                    reportBatteryInfo.setType (2);  //1、在柜子 2、不在柜子
                    remark = "通过密码:" + password + "从柜子中取出";
                    deviceExtCabinetDoor.setBarSn ("--");
                    deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.PASSWORD_CABINET_SOURCE.getDesc ()+password);
                    deviceExtCabinetDoor.setElectricity (0);
                }else{
                    logger.error ("密码{}操作,电池{}未取走",password,barSn);
                    continue;
                }

            }
            reportBatteryInfo.setStatus (remark);
            DeviceHttpReport queryBattery = selectByBarcode (barSn);
            if (Objects.isNull (queryBattery)) {
                //没有就插入一条
                reportBatteryInfo.setCtime (nowDate);
                insert (reportBatteryInfo);
            } else {
                reportBatteryInfo.setId (queryBattery.getId ( ));
                reportBatteryInfo.setUtime (nowDate);
                updateById (reportBatteryInfo);
            }


            BatteryUpdateDto batteryUpdateDto = new BatteryUpdateDto ( );
            if (StringUtils.isEmpty (barSn)) {
                batteryUpdateDto.setBarCode ("--");
            } else {
                batteryUpdateDto.setBarCode (barSn);
            }

            batteryUpdateDto.setCabinetIndex (doorNo);
            batteryUpdateDto.setOrderNo ("--");
            batteryUpdateDto.setRemark (remark);
            batteryUpdateDto.setBatteryStatus (BatteryStatus.SERVICE_CABINET.getCode ( ));
            batteryUpdateDto.setSource (BatterySourceEnums.CABINET_REPORT.getCode ( ));
            mBatUpdateDtoList.add (batteryUpdateDto);



            deviceExtCabinetDoor.setIsDeleted (DeleteStatus.NOT_DELETED.getCode ());
            deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo (deviceExtCabinetDoor);

        }
        CabinetReportBatDto cabinetReportBatDto = new CabinetReportBatDto ( );
        cabinetReportBatDto.setCabinetMac (cabinetMac);
        cabinetReportBatDto.setBatteryUpdateDtoList (mBatUpdateDtoList);
        boliweiCtrlService.commintBatteryWarehouse (cabinetReportBatDto);

    }

    @Override
    public Integer getDaySignCount() {
        return deviceHttpReportDao.getDaySignCount();
    }
}
