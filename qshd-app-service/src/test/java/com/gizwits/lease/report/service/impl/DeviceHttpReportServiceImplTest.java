package com.gizwits.lease.report.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.report.entity.DeviceHttpReport;
import com.gizwits.lease.report.service.DeviceHttpReportService;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.utils.ObjectUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;

/**
 * Copyright (C), 2018-2018, 骑士换电
 * FileName: DeviceHttpReportServiceImplTest
 * Author:   fuzball
 * Date:     2018/11/29 14:02
 * Description: ${DESCRIPTION}
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
public class DeviceHttpReportServiceImplTest {

    @Autowired
    private DeviceHttpReportService reportService;
    @Test
    public void selectByBarcode() {
        DeviceHttpReport report = reportService.selectByBarcode("");
        if(ObjectUtils.isNullOrEmpty(report)){
            report = reportService.selectByCabinetDoor("9601180037ba","12");
        }
        System.out.println(report.getId()+"|"+report.getBarcode()+"|"+report.getCabinetMac()+"|"+report.getCabinetDoors());
    }

    @Test
    public void selectByCabinetDoor() {
        DeviceHttpReport report = reportService.selectByCabinetDoor("9601180037ba","12");
        System.out.println(report.getId()+"|"+report.getBarcode()+"|"+report.getCabinetMac()+"|"+report.getCabinetDoors());
    }
}