package com.gizwits.lease.report.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.report.dto.DeviceDoorHttpReportDto;
import com.gizwits.lease.report.dto.DeviceHttpReportExport;
import com.gizwits.lease.report.entity.DeviceDoorHttpReport;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-07-22
 */
public interface DeviceDoorHttpReportService extends IService<DeviceDoorHttpReport> {

    /**
     * 单元仓记录
     * @param pageable
     * @return
     */
    Page<DeviceDoorHttpReportDto> pageList(Pageable<DeviceDoorHttpReportDto> pageable);

    /**
     * 单元仓异常导出
     * @param pageable
     * @return
     */
    Page<DeviceDoorHttpReportDto> pageListExport(Pageable<DeviceDoorHttpReportDto> pageable);

	
}
