package com.gizwits.lease.warning.dao;

import com.gizwits.lease.warning.dto.WarningEarlyConfigListDto;
import com.gizwits.lease.warning.dto.WarningEarlyConfigQueryDto;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * <p>
 * 预警信息的配置 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public interface WarningEarlyConfigDao extends BaseMapper<WarningEarlyConfig> {
    List<WarningEarlyConfigListDto> getWarningConfigList(WarningEarlyConfigQueryDto depositQueryDto);

    Integer getListCount(WarningEarlyConfigQueryDto depositQueryDto);

    /**
     * 预警通知总数
     *
     * @param warningId
     * @return
     */
    Integer getMsgCount(@Param("warningId") Integer warningId);

    /**
     * 预警已完成处理次数
     *
     * @param warningId
     * @return
     */
    Integer getMsgIsComplet(@Param("warningId") Integer warningId);

    /**
     * 预警未处理次数
     *
     * @param warningId
     * @return
     */
    Integer getMsgUntreated(@Param("warningId") Integer warningId);

    WarningEarlyConfig getMiniParameterByNumber(@Param("parameter") String parameter);

    boolean updataConfig(WarningEarlyConfig warningEarlyConfig);
}