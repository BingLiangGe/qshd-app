package com.gizwits.lease.rebootlog.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.rebootlog.dto.DeviceRebootLogDto;
import com.gizwits.lease.rebootlog.entity.DeviceRebootLog;
import com.gizwits.lease.rebootlog.dao.DeviceRebootLogDao;
import com.gizwits.lease.rebootlog.service.DeviceRebootLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-12-28
 */
@Slf4j
@Service
public class DeviceRebootLogServiceImpl extends ServiceImpl<DeviceRebootLogDao, DeviceRebootLog> implements DeviceRebootLogService {
    @Autowired
    private DeviceService deviceService;

    @Override
    public Page<DeviceRebootLog> cabinetRebootlogList(Pageable<DeviceRebootLogDto> pageable) {
        DeviceRebootLogDto rebootLog = pageable.getQuery();

        EntityWrapper<Device> deviceEntityWrapper = new EntityWrapper<>();
        deviceEntityWrapper.eq("sno",rebootLog.getCabinetSno())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        Device device = deviceService.selectOne(deviceEntityWrapper);
        if (Objects.isNull(device)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        EntityWrapper<DeviceRebootLog> wrapper = new EntityWrapper<>();
        wrapper.eq("cabinet_sno", device.getSno()).orderBy("id", false);
        //获取设备重启记录统计
        Page<DeviceRebootLog> page= new Page<DeviceRebootLog>();
        page.setCurrent(pageable.getCurrent());
        page.setTotal(pageable.getTotal());
        page.setSize(pageable.getSize());
        page  = selectPage(page,wrapper);
        List<DeviceRebootLog> list = page.getRecords();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date dateutc = new Date();
        for (DeviceRebootLog deviceRebootLog : list) {
            JSONObject jsonObject = JSONObject.parseObject(deviceRebootLog.getInfo());
            JSONObject paramObject = jsonObject.getJSONObject("param");
            if (deviceRebootLog.getType().equals(2)) {
                Long utc = paramObject.getLong("UTC");
                dateutc.setTime(utc * 1000);
                paramObject.put("UTC", dateFormat.format(dateutc));
                if (paramObject.getString("result").equals("success")) {
                    paramObject.put("result", "成功");
                } else if (paramObject.getString("result").equals("failure")) {
                    paramObject.put("result", "失败");
                }
            } else if (deviceRebootLog.getType().equals(1)) {
                Long utc = paramObject.getLong("ts");
                dateutc.setTime(utc);
                paramObject.put("ts", dateFormat.format(dateutc));
            }
            deviceRebootLog.setInfo(paramObject.toJSONString());
            //log.info("json:{}",deviceRebootLog.getInfo());
        }
        page.setRecords(list);
        int totalSize = selectCount(wrapper);
        page.setTotal(totalSize);

        return page;


    }
}
