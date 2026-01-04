package com.gizwits.lease.warning.dao;

import com.gizwits.lease.warning.dto.WarningEarlyInfoLevelDto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoListDto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoQueryDto;
import com.gizwits.lease.warning.entity.WarningEarlyInfo;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 预警信息记录 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public interface WarningEarlyInfoDao extends BaseMapper<WarningEarlyInfo> {

    List<WarningEarlyInfoListDto> getWarningInfoList(WarningEarlyInfoQueryDto depositQueryDto);

    List<WarningEarlyInfoListDto> getWarningInfoListExport(WarningEarlyInfoQueryDto depositQueryDto);

    Integer getListCount(WarningEarlyInfoQueryDto depositQueryDto);

    List<WarningEarlyInfoLevelDto> getWarningLevelNum(WarningEarlyInfoQueryDto depositQueryDto);
}