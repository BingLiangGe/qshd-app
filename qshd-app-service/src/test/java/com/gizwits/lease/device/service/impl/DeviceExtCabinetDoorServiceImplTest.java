package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUploadDto;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.service.util.test.CommonUtil;
import com.gizwits.lease.xls.bean.DataImportResult;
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

import java.io.File;
import java.io.IOException;

/**
 * @author yuqing
 * @date 2018-04-18
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
@Transactional
public class DeviceExtCabinetDoorServiceImplTest {
    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    private String sno;

    @Before
    public void prepareData() throws IOException, InvalidFormatException {
        CommonUtil.login(sysUserService);
        DataImportResult result = deviceImportService.importCabinet(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_cabinet.xlsx").getFile()));
        sno = ((DeviceExtCabinetUploadDto) result.getBeans().get(0)).getSno();
    }

    @Test
    public void list() {
        Pageable<DeviceExtCabinetDoorQueryDto> queryDtoPageable = new Pageable<>();
        queryDtoPageable.setQuery(new DeviceExtCabinetDoorQueryDto());
        queryDtoPageable.getQuery().setSno(sno);
        Page<DeviceExtCabinetDoorDto> pageResult = deviceExtCabinetDoorService.list(queryDtoPageable);

        Assert.assertEquals(0, pageResult.getTotal());
    }
}
