package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetPassword;
import com.gizwits.lease.device.dao.DeviceExtCabinetPasswordDao;
import com.gizwits.lease.device.service.DeviceExtCabinetPasswordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 电池柜扩展信息-上报最近修改过的密码 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-08-29
 */
@Service
public class DeviceExtCabinetPasswordServiceImpl extends ServiceImpl<DeviceExtCabinetPasswordDao, DeviceExtCabinetPassword> implements DeviceExtCabinetPasswordService {
    @Autowired
    private DeviceService deviceService;

    @Override
    public Page<DeviceExtCabinetPassword> cabinetPasswordList(Pageable<DeviceExtCabinetPassword> pageable) {
        DeviceExtCabinetPassword password = pageable.getQuery();
        EntityWrapper<Device> deviceEntityWrapper = new EntityWrapper<>();
        deviceEntityWrapper.eq("sno",password.getCabinetSno())
                            .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        Device device = deviceService.selectOne(deviceEntityWrapper);
        if (Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        EntityWrapper<DeviceExtCabinetPassword> wrapper = new EntityWrapper<>();
        wrapper.eq("cabinet_sno", device.getSno()).orderBy("id", false);
        //获取下发密码记录统计记录
        Page<DeviceExtCabinetPassword> page = new Page<DeviceExtCabinetPassword>();
        page.setCurrent(pageable.getCurrent());
        page.setTotal(pageable.getTotal());
        page.setSize(pageable.getSize());
        page  = selectPage(page,wrapper);
        int totalSize = selectCount(wrapper);

        return PageUtil.buildPageData(pageable, page.getRecords(), totalSize);
    }
}
