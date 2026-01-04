package com.gizwits.lease.report.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.report.dto.DeviceDoorHttpReportDto;
import com.gizwits.lease.report.dto.DeviceHttpReportExport;
import com.gizwits.lease.report.entity.DeviceDoorHttpReport;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-07-22
 */
public interface DeviceDoorHttpReportDao extends BaseMapper<DeviceDoorHttpReport> {

    List<DeviceDoorHttpReportDto> pageListExport(Pageable<DeviceDoorHttpReportDto> pageable, DeviceDoorHttpReportDto dto);

}