package com.gizwits.lease.warning.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.warning.dto.WarningEarlyConfigListDto;
import com.gizwits.lease.warning.dto.WarningEarlyConfigQueryDto;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 预警信息的配置 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public interface WarningEarlyConfigService extends IService<WarningEarlyConfig> {
    /**
     * 预警配置列表
     *
     * @param pageable
     * @return
     */
    Page<WarningEarlyConfigListDto> list(Pageable<WarningEarlyConfigQueryDto> pageable);

    /**
     * 更新预警配置
     *
     * @param warningEarlyConfig
     * @return
     */
    boolean updataConfig(WarningEarlyConfig warningEarlyConfig);

    /**
     * 查询最低配置阈值
     *
     * @param parameter 参数标识
     * @return
     */
    WarningEarlyConfig getParameterByNumberMini(String parameter);
}
