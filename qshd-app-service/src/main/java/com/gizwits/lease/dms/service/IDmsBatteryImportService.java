package com.gizwits.lease.dms.service;


import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.dto.BatteryListDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * <p>
 * dms电池设备导入 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-02-22
 */
public interface IDmsBatteryImportService extends IService<DmsBattery> {

    /**
     * 电池导入
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException;

}
