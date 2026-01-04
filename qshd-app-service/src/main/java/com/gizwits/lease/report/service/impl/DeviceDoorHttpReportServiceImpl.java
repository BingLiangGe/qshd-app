package com.gizwits.lease.report.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.enums.DeviceCabinetDoorEnableStatus;
import com.gizwits.lease.enums.DeviceDoorHttpReportCommonEnums;
import com.gizwits.lease.report.dto.DeviceDoorHttpReportDto;
import com.gizwits.lease.report.dto.DeviceHttpReportExport;
import com.gizwits.lease.report.entity.DeviceDoorHttpReport;
import com.gizwits.lease.report.dao.DeviceDoorHttpReportDao;
import com.gizwits.lease.report.service.DeviceDoorHttpReportService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-07-22
 */
@Service
public class DeviceDoorHttpReportServiceImpl extends ServiceImpl<DeviceDoorHttpReportDao, DeviceDoorHttpReport> implements DeviceDoorHttpReportService {

    @Autowired private DeviceDoorHttpReportDao deviceDoorHttpReportDao;

    @Override
    public Page<DeviceDoorHttpReportDto> pageList(Pageable<DeviceDoorHttpReportDto> pageable) {
        int size = pageable.getSize();
        int current = pageable.getCurrent();


        List<DeviceDoorHttpReportDto> list = deviceDoorHttpReportDao.pageListExport(pageable, pageable.getQuery());
        Page<DeviceDoorHttpReportDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        if(size != 10){
            page.setSize(size);
            page.setCurrent(current);
        }
        return page;
    }

    private Pageable<DeviceDoorHttpReportDto> setQuery(Pageable<DeviceDoorHttpReportDto> pageable){

        DeviceDoorHttpReportDto query = pageable.getQuery();
        Object batteryType = query.getBatteryType();
        Object changeType = query.getChangeType();
        Object connectType = query.getConnectType();
        Object doorType = query.getDoorType();
        Object switchType = query.getSwitchType();
        if(batteryType instanceof String && batteryType == ""){
            query.setBatteryType(null);
        }
        if(changeType instanceof String && changeType == ""){
            query.setChangeType(null);
        }
        if(connectType instanceof String && connectType == ""){
            query.setConnectType(null);
        }
        if(doorType instanceof String && doorType == ""){
            query.setDoorType(null);
        }
        if(switchType instanceof String && switchType == ""){
            query.setSwitchType(null);
        }
        pageable.setQuery(query);
        return pageable;

    }

    @Override
    public Page<DeviceDoorHttpReportDto> pageListExport(Pageable<DeviceDoorHttpReportDto> pageable) {
        pageable = setQuery(pageable);
        List<DeviceDoorHttpReportDto> list = deviceDoorHttpReportDao.pageListExport(pageable, pageable.getQuery());
        if( !ParamUtil.isNullOrEmptyOrZero(list)){
            for(DeviceDoorHttpReportDto dhre : list){
                Object batteryType = dhre.getBatteryType();
                Object changeType = dhre.getChangeType();
                Object connectType = dhre.getConnectType();
                Object switchType = dhre.getSwitchType();
                Object doorEnable = dhre.getDoorEnable();
                Object doorType = dhre.getDoorType();
                if(Objects.nonNull(batteryType)){
                    dhre.setBatteryType(DeviceDoorHttpReportCommonEnums.getName(Integer.parseInt(batteryType.toString())));
                }
                if(Objects.nonNull(changeType)){
                    dhre.setChangeType(DeviceDoorHttpReportCommonEnums.getName(Integer.parseInt(changeType.toString())));
                }
                if(Objects.nonNull(connectType)){
                    dhre.setConnectType(DeviceDoorHttpReportCommonEnums.getName(Integer.parseInt(connectType.toString())));
                }
                if(Objects.nonNull(switchType)){
                    dhre.setSwitchType(DeviceDoorHttpReportCommonEnums.getName(Integer.parseInt(switchType.toString())));
                }
                if(Objects.nonNull(doorEnable)){
                    dhre.setDoorEnable(DeviceCabinetDoorEnableStatus.getName(Integer.parseInt(doorEnable.toString())));
                }
                if(Objects.nonNull(doorType)){
                    if("0".equals(doorType.toString())){ //0 关闭  1 开启
                        dhre.setDoorType("关闭");
                    }
                    if("1".equals(doorType.toString())){
                        dhre.setDoorType("开启");
                    }
                }
            }
        }
        Page<DeviceDoorHttpReportDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        return page;
    }

}
