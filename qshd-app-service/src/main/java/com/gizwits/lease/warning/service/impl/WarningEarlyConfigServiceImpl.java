package com.gizwits.lease.warning.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.warning.dto.WarningEarlyConfigListDto;
import com.gizwits.lease.warning.dto.WarningEarlyConfigQueryDto;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.gizwits.lease.warning.dao.WarningEarlyConfigDao;
import com.gizwits.lease.warning.service.WarningEarlyConfigService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 预警信息的配置 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Service
public class WarningEarlyConfigServiceImpl extends ServiceImpl<WarningEarlyConfigDao, WarningEarlyConfig> implements WarningEarlyConfigService {

    @Autowired
    private WarningEarlyConfigDao warningEarlyConfigDao;
    /**
     * 预警配置列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<WarningEarlyConfigListDto> list(Pageable<WarningEarlyConfigQueryDto> pageable) {
        Page<WarningEarlyConfigListDto> page = new Page<>();
        WarningEarlyConfigQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new WarningEarlyConfigQueryDto();
        }
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        List<WarningEarlyConfigListDto> listDtos = warningEarlyConfigDao.getWarningConfigList(queryDto);
        Integer total = warningEarlyConfigDao.getListCount(queryDto);
        page.setTotal(total);
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(listDtos);
        page.setTotal(total);
        return page;
    }

    /**
     * 更新预警配置
     *
     * @param warningEarlyConfig
     * @return
     */
    @Override
    public boolean updataConfig(WarningEarlyConfig warningEarlyConfig) {
        return warningEarlyConfigDao.updataConfig(warningEarlyConfig);
    }

    /**
     * 查询最低配置阈值
     *
     * @param parameter 参数标识
     * @return
     */
    @Override
    public WarningEarlyConfig getParameterByNumberMini(String parameter) {
        WarningEarlyConfig earlyConfig = warningEarlyConfigDao.getMiniParameterByNumber(parameter);
        if (Objects.isNull(earlyConfig)) {
            return null;
        }
        return earlyConfig;
    }


}
