package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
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
import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
@Transactional
public class DeviceExtCabinetServiceImplTest {

    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    private String sno;

    @Before
    public void prepareData() throws IOException, InvalidFormatException {
        CommonUtil.login(sysUserService);
        DataImportResult result = deviceImportService.importCabinet(new File(DeviceImportServiceImplTest.class.getResource("/test_import_template/device_cabinet.xlsx").getFile()));
        sno = ((DeviceExtCabinetUploadDto) result.getBeans().get(0)).getSno();
    }

    @Test
    public void list() {
        Pageable<DeviceExtCabinetQueryDto> search = new Pageable<>();
        search.setQuery(new DeviceExtCabinetQueryDto());

        Page<DeviceExtCabinetDto> dataPage = deviceExtCabinetService.list(search);

        List<DeviceExtCabinetDto> dataList = dataPage.getRecords();

        Assert.assertTrue(dataList.size() > 0);

        DeviceExtCabinetDto find = null;

        for (DeviceExtCabinetDto dto : dataList) {
            Assert.assertTrue(dto.getType() == 1);
            if (dto.getSno().equalsIgnoreCase(sno)) {
                find = dto;
                break;
            }
        }

        Assert.assertNotNull(find);

        DeviceExtCabinetDto cabinetDto = deviceExtCabinetService.get(find.getSno());

        Assert.assertNotNull(cabinetDto);

        Assert.assertEquals(find.getSno(), cabinetDto.getSno());
        Assert.assertEquals(find.getName(), cabinetDto.getName());
        Assert.assertEquals(find.getLaunchAreaId(), cabinetDto.getLaunchAreaId());

        DeviceExtCabinetUpdateDto updateDto = new DeviceExtCabinetUpdateDto();

        updateDto.setSno(cabinetDto.getSno());
        updateDto.setShowInClient(false);
        updateDto.setAddress("new address");
        updateDto.setProvince("广东省");
        updateDto.setCity("广州市");
        updateDto.setArea("白云区");

        deviceExtCabinetService.update(updateDto);

        cabinetDto = deviceExtCabinetService.get(find.getSno());

        Assert.assertNotNull(cabinetDto);

        Assert.assertEquals(updateDto.getAddress(), cabinetDto.getAddress());
        Assert.assertEquals("广东省", cabinetDto.getProvince());
        Assert.assertEquals("广州市", cabinetDto.getCity());
        Assert.assertEquals("白云区", cabinetDto.getArea());
    }

    @Test
    public void findByPosition() {
        DeviceExtCabinetDto cabinetDto = deviceExtCabinetService.get(sno);
        Assert.assertNotNull(cabinetDto);

        DevicePositionQueryDto queryDto = new DevicePositionQueryDto();
        queryDto.setRectangle(new DevicePositionQueryRectangleDto());
        queryDto.getRectangle().setX1(cabinetDto.getLongitude().doubleValue() - 0.002);
        queryDto.getRectangle().setX2(cabinetDto.getLongitude().doubleValue() + 0.002);
        queryDto.getRectangle().setY1(cabinetDto.getLatitude().doubleValue() - 0.002);
        queryDto.getRectangle().setY2(cabinetDto.getLatitude().doubleValue() + 0.002);
        queryDto.setLatitude(cabinetDto.getLatitude().doubleValue() - 0.0003);
        queryDto.setLongitude(cabinetDto.getLongitude().doubleValue() - 0.0003);

        List<DeviceExtCabinetPositionDto> positionDtos = deviceExtCabinetService.findByPosition(queryDto);

        Assert.assertTrue(positionDtos.size() > 0);
        Assert.assertTrue(positionDtos.get(0).getDistance() != 0);

        queryDto.setRectangle(null);
        queryDto.setRadius(2);

        positionDtos = deviceExtCabinetService.findByPosition(queryDto);

        Assert.assertTrue(positionDtos.size() > 0);
        Assert.assertTrue(positionDtos.get(0).getDistance() != 0);
    }
}
