package com.gizwits.lease.util;

import com.baomidou.mybatisplus.enums.SqlLike;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUpdateDto;
import org.apache.commons.lang.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class AreaUtil {

    public static DeviceLaunchArea createDeviceLaunchAreaBy(String name, DeviceExtCabinetUpdateDto updateDto, SysUser sysUser) {
        DeviceLaunchArea deviceLaunchArea = new DeviceLaunchArea();
        deviceLaunchArea.setAddress(updateDto.getAddress());
        deviceLaunchArea.setProvince(updateDto.getProvince());
        deviceLaunchArea.setCity(updateDto.getCity());
        deviceLaunchArea.setArea(updateDto.getArea());
        deviceLaunchArea.setAddress(updateDto.getAddress());
        deviceLaunchArea.setUtime(new Date());
        deviceLaunchArea.setCtime(deviceLaunchArea.getUtime());
        deviceLaunchArea.setSysUserId(sysUser.getId());
        deviceLaunchArea.setSysUserName(sysUser.getUsername());
        deviceLaunchArea.setName(name);
        deviceLaunchArea.setPersonInCharge(sysUser.getUsername());
        deviceLaunchArea.setMobile(sysUser.getMobile());
        if (StringUtils.isBlank(deviceLaunchArea.getMobile())) {
            deviceLaunchArea.setMobile("0");
        }
        deviceLaunchArea.setLatitude("39.92");
        deviceLaunchArea.setLongitude("116.46");

        return deviceLaunchArea;
    }

    public static DeviceLaunchArea createDeviceLaunchAreaBy(String name, ChinaArea[] chinaAreas, String address, SysUser sysUser) {
        DeviceLaunchArea deviceLaunchArea = new DeviceLaunchArea();
        deviceLaunchArea.setAddress(address);
        if (chinaAreas[0] != null) {
            deviceLaunchArea.setProvince(chinaAreas[0].getName());
        }
        if (chinaAreas[1] != null) {
            deviceLaunchArea.setCity(chinaAreas[1].getName());
        }
        if (chinaAreas[2] != null) {
            deviceLaunchArea.setArea(chinaAreas[2].getName());
        }
        deviceLaunchArea.setUtime(new Date());
        deviceLaunchArea.setCtime(deviceLaunchArea.getUtime());
        deviceLaunchArea.setSysUserId(sysUser.getId());
        deviceLaunchArea.setSysUserName(sysUser.getUsername());
        deviceLaunchArea.setName(name);
        deviceLaunchArea.setPersonInCharge(sysUser.getUsername());
        deviceLaunchArea.setMobile(sysUser.getMobile());
        if (StringUtils.isBlank(deviceLaunchArea.getMobile())) {
            deviceLaunchArea.setMobile("0");
        }
        deviceLaunchArea.setLatitude("39.92");
        deviceLaunchArea.setLongitude("116.46");

        return deviceLaunchArea;
    }
    //使用循环判断
    public static boolean cityLoop(String[] arr,String city){
        for(String s:arr) {
            if (s.equals(cutSuffix(city))){
                return true;
            }
        }
        return false;
    }

    public static String cutSuffix(String area) {
        return  area.endsWith("省") || area.endsWith("市") ? area.substring(0, area.length() - 1) : area;
    }

    public static Wrapper wrapLike(Wrapper wrapper, String province, String city) {
        if (StringUtils.isBlank(province) || StringUtils.isBlank(city)) return wrapper;
        return wrapper.like("province", cutSuffix(province), SqlLike.RIGHT).like("city", cutSuffix(city), SqlLike.RIGHT);
    }
}
