package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.device.entity.DeviceExtDisabelConfig;
import com.gizwits.lease.device.dao.DeviceExtDisabelConfigDao;
import com.gizwits.lease.device.entity.dto.DeviceExtDisabelAddDto;
import com.gizwits.lease.device.entity.dto.DeviceExtDisableconfigQueryDto;
import com.gizwits.lease.device.service.DeviceExtDisabelConfigService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 后台配置自动禁仓条码列表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-15
 */
@Service
public class DeviceExtDisabelConfigServiceImpl extends ServiceImpl<DeviceExtDisabelConfigDao, DeviceExtDisabelConfig> implements DeviceExtDisabelConfigService {

    @Autowired
    private DeviceExtDisabelConfigDao deviceExtDisabelConfigDao;
    /**
     * 获取列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<DeviceExtDisabelConfig> getPage(Pageable<DeviceExtDisableconfigQueryDto> pageable) {
        DeviceExtDisableconfigQueryDto queryDto= pageable.getQuery();
        if (queryDto == null) {
            queryDto = new DeviceExtDisableconfigQueryDto();
        }
        Page<DeviceExtDisabelConfig> disabelConfigPage = new Page<>();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        List<DeviceExtDisabelConfig> list = deviceExtDisabelConfigDao.getList(queryDto);
        Integer total = deviceExtDisabelConfigDao.countNum(queryDto);
        BeanUtils.copyProperties(pageable, disabelConfigPage);
        disabelConfigPage.setRecords(list);
        disabelConfigPage.setTotal(total);
        return disabelConfigPage;
    }

    /**
     * 查询后台配置的需禁仓条码
     *
     * @param barcode
     * @return
     */
    @Override
    public DeviceExtDisabelConfig getBarCode(String barcode) {
        EntityWrapper<DeviceExtDisabelConfig> wrapper = new EntityWrapper<>();
        wrapper.eq("bar_code",barcode)
                .eq("is_deleted",0)
                .eq("is_disable",0)
                .last("limit 1");

        DeviceExtDisabelConfig deviceExtDisabelConfig = selectOne(wrapper);

        return deviceExtDisabelConfig;
    }

    /**
     * 添加禁仓电池
     *
     * @param addDto
     * @param sysUser
     * @return
     */
    @Override
    public DeviceExtDisabelConfig addDisableBattery(DeviceExtDisabelAddDto addDto, SysUser sysUser) {
        DeviceExtDisabelConfig deviceExtDisabelConfig = getBarCode(addDto.getBarCode());
        if(Objects.nonNull(deviceExtDisabelConfig)){
            LeaseException.throwSystemException(LeaseExceEnums.DISABLE_BATTERY_INSERT_ERROR);
        }
        deviceExtDisabelConfig = new DeviceExtDisabelConfig();
        deviceExtDisabelConfig.setBarCode(addDto.getBarCode());
        deviceExtDisabelConfig.setCtime(new Date());
        deviceExtDisabelConfig.setReason(addDto.getReason());
        deviceExtDisabelConfig.setIsDisable(0);
        deviceExtDisabelConfig.setIsDeleted(0);
        deviceExtDisabelConfig.setSysUserId(sysUser.getId());
        deviceExtDisabelConfig.setSysUserName(sysUser.getUsername());
        insert(deviceExtDisabelConfig);
        return deviceExtDisabelConfig;
    }

    /**
     * 删除禁仓电池条码
     *
     * @param id
     * @return
     */
    @Override
    public boolean delDisableBattery(Integer id) {
        EntityWrapper<DeviceExtDisabelConfig> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("id",id);
        DeviceExtDisabelConfig deviceExtDisabelConfig= selectById(id);
        if(Objects.nonNull(deviceExtDisabelConfig)){
            deviceExtDisabelConfig.setIsDeleted(1);
            updateById(deviceExtDisabelConfig);
            return true;
        }
        return false;
    }
}
