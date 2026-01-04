package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.BatteryLossRecord;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUpdateDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUploadDto;
import com.gizwits.lease.device.service.BatteryLossRecordService;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.service.util.test.CommonUtil;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author yuqing
 * @date 2018-04-18
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
@Transactional
public class DeviceExtBatteryServiceImplTest {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    private String sno;

    @Autowired
    BatteryLossRecordService batteryLossRecordService;

    @Autowired
    IDmsBatteryService dmsBatteryService;

    @Autowired
    OrderBaseService orderBaseService;

    Logger logger = LoggerFactory.getLogger(DeviceExtBatteryServiceImplTest.class);

//    @Before
//    public void prepareData() throws IOException, InvalidFormatException {
//        CommonUtil.login(sysUserService);
//        DataImportResult result = deviceImportService.importBattery(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_battery.xlsx").getFile()));
//        sno = ((DeviceExtBatteryUploadDto) result.getBeans().get(0)).getSno();
//    }
//
//    @Test
//    public void list() {
//        DeviceExtBatteryDto dto = deviceExtBatteryService.detail(sno);
//
//        Assert.assertNotNull(dto);
//
//        Pageable<DeviceExtBatteryQueryDto> dtoPageable = new Pageable<>();
//        dtoPageable.setQuery(new DeviceExtBatteryQueryDto());
//        dtoPageable.getQuery().setSearch("barCode");
//        dtoPageable.getQuery().setKeyword("1");
//
//        Page<DeviceExtBatteryDto> dataPage = deviceExtBatteryService.list(dtoPageable);
//
//        Assert.assertNotNull(dataPage);
//
//        Assert.assertTrue(dataPage.getTotal() > 0);
//
//        DeviceExtBatteryDto find = null;
//
//        for (DeviceExtBatteryDto item : dataPage.getRecords()) {
//            Assert.assertTrue(item.getType() == 2);
//            if (Objects.equals(item.getSno(), sno)) {
//                find = item;
//                break;
//            }
//        }
//
//        Assert.assertNotNull(find);
//
//        Assert.assertEquals(dto.getName(), find.getName());
//        Assert.assertEquals(dto.getMac(), find.getMac());
//
//        DeviceExtBatteryUpdateDto updateDto = new DeviceExtBatteryUpdateDto();
//        updateDto.setSno(sno);
//        updateDto.setBarCode("ABC");
//        updateDto.setMac("EFG");
//        deviceExtBatteryService.update(updateDto);
//
//        dto = deviceExtBatteryService.detail(sno);
//
//        Assert.assertEquals("ABC", dto.getBarCode());
//        Assert.assertEquals("EFG", dto.getMac());
//    }
//
//    @Test
//    public void delete() {
//        deviceExtBatteryDao.deleteSoft(sno);
//    }


//    @Test
//    @Transactional
//    @Rollback(false)
//    public void lostBatteryExportToDms(){
//        EntityWrapper<BatteryLossRecord> entityWrapper = new EntityWrapper<>();
//        List<BatteryLossRecord> batteryLossRecords= batteryLossRecordService.selectList(entityWrapper);
//
//
//        int count=0;
//        int backCount=0;
//
//        for (int i = 0; i <batteryLossRecords.size() ; i++) {
//            BatteryLossRecord batteryLossRecord=batteryLossRecords.get(i);
//            EntityWrapper<DeviceExtBattery> batteryEntityWrapper= new EntityWrapper<>();
//            batteryEntityWrapper.eq("sno",batteryLossRecord.getSno())
//                                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
//            DeviceExtBattery battery=deviceExtBatteryService.selectOne(batteryEntityWrapper);
//
//
//
//            String barCode="";
//            if (Objects.isNull(battery)){
////                logger.info("====>"+batteryLossRecord.getOrderNo()+"===>"+batteryLossRecord.getSno());
//                barCode=batteryLossRecord.getSno();
//            }else {
////                logger.info("====>"+batteryLossRecord.getOrderNo()+"===>"+battery.getBarCode());
//                barCode=battery.getBarCode();
//            }
//
//            if (!StringUtils.isEmpty(barCode)){
//                EntityWrapper<DmsBattery> dmsBatteryEntityWrapper= new EntityWrapper<>();
//                dmsBatteryEntityWrapper.eq("bar_code",barCode);
//                DmsBattery dmsBattery = dmsBatteryService.selectOne(dmsBatteryEntityWrapper);
//                if (Objects.nonNull(dmsBattery)){
//                    if (!dmsBattery.getStatus().equals(8)){
//                        backCount++;
////                        logger.error("回归的电池条码====>"+dmsBattery.getBarCode()+"状态===>"+dmsBattery.getStatus());
//                    }
////                    logger.error("条码====>"+dmsBattery.getBarCode()+"状态===>"+dmsBattery.getStatus());
//                }else{
////                    logger.error("未在电池丢失表条码====>"+barCode+" 订单号:"+batteryLossRecord.getOrderNo());
//
//                    OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(batteryLossRecord.getOrderNo());
//                    String city=  orderBase.getServiceModeName();
//                    logger.error("未在电池丢失表条码====>"+barCode+" 订单号:"+batteryLossRecord.getOrderNo()+"  城市:"+city);
//                    DmsBattery dmsBatteryInsert = new DmsBattery();
//                    dmsBatteryInsert.setSno(dmsBatteryService.generatetBatteryDeviceSno());
//                    dmsBatteryInsert.setBarCode(barCode);
////                    dmsBatteryInsert.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
//                    dmsBatteryInsert.setCity(city+"市");
//                    dmsBatteryInsert.setProvince("广东省");
//                    Date nowDate = new Date();
//                    dmsBatteryInsert.setCtime(batteryLossRecord.getCtime());
//                    dmsBatteryInsert.setUtime(batteryLossRecord.getCtime());
//                    dmsBatteryInsert.setCabinetMac(orderBase.getMac());
//                    dmsBatteryInsert.setCabinetDoor(orderBase.getRentalCabinetIndex());
//                    dmsBatteryInsert.setRemark("1月25日之前电池丢失数据导入");
//                    dmsBatteryInsert.setLoseTime(batteryLossRecord.getCtime());
//                    dmsBatteryInsert.setOrderNo(batteryLossRecord.getOrderNo());
//                    dmsBatteryInsert.setStatus(8);
////                    dmsBatteryService.insert(dmsBatteryInsert);
//                    count++;
//                }
//
//
//            }
//        }
//        try {
//            Thread.currentThread().sleep(30000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//        logger.error("电池条数:"+count+"  回归的电池:"+backCount);
//    }
}
