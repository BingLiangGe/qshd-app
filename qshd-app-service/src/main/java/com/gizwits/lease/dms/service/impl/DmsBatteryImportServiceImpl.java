package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dao.DmsBatteryMapper;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.device.entity.DmsCabinetReportExcp;
import com.gizwits.lease.dms.dto.BatteryListDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.Enterprise;
import com.gizwits.lease.electricvehicle.service.impl.ElectricVehicleServiceImpl;
import com.gizwits.lease.enums.CabinetReportExcpStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * <p>
 * dms电池设备导入 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-02-22
 */
@Service
public class DmsBatteryImportServiceImpl extends ServiceImpl<DmsBatteryMapper, DmsBattery> implements IDmsBatteryImportService {

    Logger logger = LoggerFactory.getLogger(DmsBatteryImportServiceImpl.class);

    @Autowired
    private DmsBatteryMapper batteryDao;

    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    public DmsBatteryServiceImpl dmsBatteryService;

    @Autowired
    public  IDmsBatteryLifeRecordService batteryLifeRecordService;


    @Override
    public DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException {
        DmsBatteryImportServiceImpl.DmsBatteryDataImport dmsBatteryDataImport = new DmsBatteryImportServiceImpl.DmsBatteryDataImport(is);
        dmsBatteryDataImport.read();
        return dmsBatteryDataImport.getResults();
    }

    private class DmsBatteryDataImport extends SimpleDataImport {

        public DmsBatteryDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("dms_device_battery", xlsFile, DmsBattery.class);
        }

        public DmsBatteryDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("dms_device_battery", xlsFile, DmsBattery.class);
        }

        public DmsBatteryDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("dms_device_battery", xlsFile, DmsBattery.class);
        }

        @Override
        protected Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
            if (item == null || type == null) return null;
            Object val = super.getValue(item, type, content, secValue);
            if (val != null) return val;
            return content;
        }



        @Override
        protected void doImport(Object bean, int rowIdx) {
            DmsBattery dmsBat = (DmsBattery) bean;

            String barcode  = dmsBat.getBarCode();

//            if(barcode!= null){
//                //替换条码中KD为0Y
//                barcode = barcode.replaceFirst("KD","0Y");
//            }

            boolean result = false;
            if(StringUtils.isEmpty(barcode)){
                LeaseException.throwSystemException(LeaseExceEnums.EMPTY_CODE);
            }

            if (barcode.length()<15 || barcode.length()>30 || !barcode.matches("((\\d)|([a-z])|([A-Z]))+")){
                result =false;
                //条码不符合规范
                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
                LeaseException.throwSystemException(LeaseExceEnums.INVALID_BARSN_CODE,messqge);
            }

            DmsUser  userOperator =  dmsUserService.getCurrentUser();
            if (Objects.isNull(userOperator)){
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barcode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            DmsBattery dmsBattery = selectOne(wrapper);

            Date nowDate = new Date();
            if (Objects.nonNull(dmsBattery)){
                dmsBattery.setCancellation(false);
                dmsBattery.setReasons("2019-06-12 批量导入注销 电池丢失");
//                if (dmsBattery.getUserId() == null || !dmsBattery.getUserId().equals(userOperator.getId())){
//                    dmsBattery.setUserId(userOperator.getId());
//                    dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
//                    dmsBattery.setCity(userOperator.getCity());
//                    dmsBattery.setProvince(userOperator.getProvince());
//                    dmsBattery.setUtime(nowDate);
                    result = updateById(dmsBattery);
//                }else{
//                    String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
//                    LeaseException.throwSystemException(LeaseExceEnums.REPEATE_IN_WAREHOUSE,messqge);
//                }
            }else{
                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
                    LeaseException.throwSystemException(LeaseExceEnums.REPEATE_IN_WAREHOUSE,messqge);
            }/*else{
                dmsBattery = new DmsBattery();
                dmsBattery.setSno(dmsBatteryService.generatetBatteryDeviceSno());
                dmsBattery.setCtime(nowDate);
                dmsBattery.setUserId(userOperator.getId());
                dmsBattery.setBarCode(barcode);
                dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                dmsBattery.setCity(userOperator.getCity());
                dmsBattery.setProvince(userOperator.getProvince());
                dmsBattery.setUtime(nowDate);
                dmsBattery.setEntryTime(nowDate);
                result = insert(dmsBattery);
            }*/
            if (result){
                DmsBatteryLifeRecord batteryLifeRecordIn = new DmsBatteryLifeRecord();
                batteryLifeRecordIn.setUserId(userOperator.getId());
                batteryLifeRecordIn.setBarCode(barcode);
                batteryLifeRecordIn.setLifeStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                batteryLifeRecordIn.setCtime(new Date());
                batteryLifeRecordService.insert(batteryLifeRecordIn);
            }
        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }


}
