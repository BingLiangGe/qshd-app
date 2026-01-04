package com.gizwits.lease.device.service.impl;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.SpecialProduct;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUploadDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUploadDto;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.OrderDetailDto;
import com.gizwits.lease.order.dto.OrderListDto;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.service.util.test.CommonUtil;
import com.gizwits.lease.util.EventUtil;
import com.gizwits.lease.xls.bean.DataImportResult;

/**
 * @author yuqing
 * @date 2018-04-19
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
@Transactional
public class OrderBaseServiceImplTest {

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private DeviceDao deviceDao;

    private String orderNo = "123344559831341";

    private String cabinetSno;

    private String batterySno;

    private String barCode;

	@Autowired
	private EventUtil eventUtil;

    @Autowired
    private RedisService redisService;


    @Before
    public void prepare() throws IOException, InvalidFormatException {
        CommonUtil.login(sysUserService);
        DataImportResult result = deviceImportService.importCabinet(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_cabinet.xlsx").getFile()));
        cabinetSno = ((DeviceExtCabinetUploadDto) result.getBeans().get(0)).getSno();
        result = deviceImportService.importBattery(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_battery.xlsx").getFile()));
        batterySno = ((DeviceExtBatteryUploadDto) result.getBeans().get(0)).getSno();
        barCode = ((DeviceExtBatteryUploadDto) result.getBeans().get(0)).getBarCode();

        OrderBase orderBase = new OrderBase();
        orderBase.setOrderNo(orderNo);
        orderBase.setSno(batterySno);
        orderBase.setCtime(new Date());
        orderBase.setUtime(orderBase.getCtime());
        orderBase.setMac(((DeviceExtBatteryUploadDto) result.getBeans().get(0)).getMac());
        orderBase.setCommand("1");
        orderBase.setServiceModeName("1");
        orderBase.setOrderStatus(1);
        orderBase.setUserId(1);

        orderBaseDao.insert(orderBase);
        eventUtil.publish(orderBase, EventDeviceStatusTypeEnum.USER_OPERATION, "预支付中");


        DeviceExtBattery battery = new DeviceExtBattery();
        battery.setSno(batterySno);
        battery.setCabinetSno(cabinetSno);

        deviceExtBatteryDao.updateById(battery);
    }

    @Test
    public void getOrderListDtoPageForBattery() {
        OrderQueryDto orderQueryDto = new OrderQueryDto();
        orderQueryDto.setBarCode(barCode);
        orderQueryDto.setCurrentPage(0);
        orderQueryDto.setPagesize(20);
        Page<OrderListDto> page = orderBaseService.getOrderListDtoPageForBattery(orderQueryDto);

        Assert.assertNotNull(page);
        Assert.assertTrue(page.getTotal() == 1);

        Device cabinet = deviceDao.selectById(cabinetSno);

        Assert.assertNotNull(cabinet);

        OrderListDto dto = page.getRecords().get(0);
        Assert.assertEquals(barCode, dto.getBarCode());
        Assert.assertEquals(batterySno, dto.getOrderBaseListDto().getSno());
        Assert.assertEquals(cabinet.getName(), dto.getLeaseLocation());
    }

    @Test
    public void orderDetail() {
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(orderNo);
        OrderDetailDto orderDetailDto = orderBaseService.orderDetail(orderBase);

        Assert.assertNotNull(orderDetailDto);
        Assert.assertEquals(barCode, orderDetailDto.getBarCode());
    }

    @Test
    public void testMacRides(){
        String mac =  "862174031507395";
        JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, mac);
        Date upTime = status.getDate("status_time");
        System.out.println(upTime);
    }



}
