package com.gizwits.lease.device.service.impl;

import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.service.util.test.CommonUtil;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;

/**
 * @author yuqing
 * @date 2018-04-17
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
@Transactional
public class DeviceImportServiceImplTest {

    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private SysUserService sysUserService;

    @Before
    public void login() {
        CommonUtil.login(sysUserService);
    }

    @Test
    public void importCabinet() throws IOException, InvalidFormatException {
        deviceImportService.importCabinet(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_cabinet.xlsx").getFile()));
    }

    @Test
    public void importBattery() throws IOException, InvalidFormatException {
        deviceImportService.importBattery(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_battery.xlsx").getFile()));
    }

}
