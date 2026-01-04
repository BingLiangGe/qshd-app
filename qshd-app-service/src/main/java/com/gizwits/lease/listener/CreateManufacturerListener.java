package com.gizwits.lease.listener;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.gizwits.boot.enums.SysUserType;
import com.gizwits.boot.event.SysUserCreatedEvent;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.manager.entity.Manufacturer;
import com.gizwits.lease.manager.service.ManufacturerService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Listener - 创建厂商
 *
 * @author lilh
 * @date 2017/7/26 19:39
 */
@Component
public class CreateManufacturerListener implements ApplicationListener<SysUserCreatedEvent> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreateManufacturerListener.class);

    @Autowired
    private ManufacturerService manufacturerService;

    @Autowired
    private SysUserService sysUserService;

    @Override
    @Async
    public void onApplicationEvent(SysUserCreatedEvent event) {
        if (support(event)) {
            saveManufacturer(event);
        }
    }

    private void saveManufacturer(SysUserCreatedEvent event) {
        SysUser user = event.getSysUser();
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setCtime(new Date());
        manufacturer.setUtime(new Date());
        manufacturer.setName(StringUtils.isEmpty(user.getNickName()) ? user.getUsername() : user.getNickName());
        manufacturer.setSysAccountId(user.getId());
        manufacturer.setSysUserId(user.getSysUserId());
        manufacturer.setSysUserName(user.getUsername());
        manufacturerService.insert(manufacturer);
        LOGGER.info("创建厂商【" + user.getUsername() + "】成功");

        // 更新 SysUser 的 isAdmin 和 parentAdminId 字段
        SysUser creator = sysUserService.selectById(user.getSysUserId());
        SysUser groupOwner = sysUserService.getSysUserOwner(creator);
        boolean result = sysUserService.updateSysUserAdmin(user.getId(), SysUserType.MANUFACTURER, groupOwner.getId());
        if (!result) {
            LOGGER.error("updateSysUserAdmin id {} fail", user.getId());
        }
    }

    private boolean support(SysUserCreatedEvent event) {
        String[] manufacturerRoleIds = SysConfigUtils.get(CommonSystemConfig.class).getDefaultManufacturerRoleId().split(",");
        List<Integer> roleIds = Arrays.stream(manufacturerRoleIds).map(Integer::valueOf).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(event.getRoleIds()) && event.getRoleIds().stream().anyMatch(roleIds::contains);
    }

}
