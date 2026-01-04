package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.dao.CabinetEnergyDao;
import com.gizwits.lease.device.entity.CabinetEnergy;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.ElectricalRecording;
import com.gizwits.lease.device.entity.dto.CabinetEnergyDto;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.ICabinetEnergyService;
import com.gizwits.lease.device.service.IElectricalRecordingService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author micheal
 * @since 2018-09-20
 */
@Service
public class CabinetEnergyServiceImpl extends ServiceImpl<CabinetEnergyDao, CabinetEnergy> implements ICabinetEnergyService {

    @Autowired
    private CabinetEnergyDao cabinetEnergyDao;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private IElectricalRecordingService electricalRecordingService;

    @Override
    public Double getSvmDayuse(Date startTime, Date endTime) {
        return cabinetEnergyDao.getSvmDayuse(startTime,endTime);
    }

    @Override
    public Page<CabinetEnergyDto> getMonthlyRecord(Pageable<CabinetEnergyDto> pageable) {
        CabinetEnergyDto cabinetEnergyDto = pageable.getQuery();
        List<CabinetEnergyDto> list = cabinetEnergyDao.getMonthlyRecord(cabinetEnergyDto.getSno());

        //获取到柜子信息
        Device device =  deviceService.selectById(cabinetEnergyDto.getSno());
        Integer settlementDay = null;
        if(device.getSettlementDay() == null){
            list = null;
        }else{
            settlementDay = device.getSettlementDay();
        }
        for(CabinetEnergyDto cabinetEnergy : list){
            String monthTime = cabinetEnergy.getMonthTime();
            cabinetEnergy.setCtime(DateUtil.yeatMonthDay(monthTime+"-"+settlementDay,1));
        }
        Page<CabinetEnergyDto> pages = new Page<>();
        pages.setRecords(list);
        return PageUtil.buildPageData(pageable,list,pageable.getTotal());
    }

    @Override
    public Page<CabinetEnergyDto> getDayRecord(Pageable<CabinetEnergyDto> pageable) {
        CabinetEnergyDto cabinetEnergyDto = pageable.getQuery();
        if(cabinetEnergyDto.getIsSearch() == null){
            ElectricalRecording electricalRecording = electricalRecordingService.selectById(cabinetEnergyDto.getId());
            if(electricalRecording == null){
                //获取上一条柜子电费结算的日期
                EntityWrapper<ElectricalRecording> energyEntityWrapper = new EntityWrapper<>();
                energyEntityWrapper.eq("mac",cabinetEnergyDto.getMac());
                energyEntityWrapper.orderBy("ctime",false);
                List<ElectricalRecording> list = electricalRecordingService.selectList(energyEntityWrapper);
               ElectricalRecording cabinetEnergy = list.get(0);
                cabinetEnergyDto.setStartTime(DateUtil.yeatMonthDay(DateUtil.date2HumanText(cabinetEnergy.getCtime(),"yyyy-MM-dd"),1));
                cabinetEnergyDto.setEndTime(DateUtil.yeatMonthDay(DateUtil.date2HumanText(new Date(),"yyyy-MM-dd"),2));
            }else{
                String section = electricalRecording.getSection();
                String startTime = section.substring(0,10);
                String endTime = section.substring(11,21);
                cabinetEnergyDto.setStartTime(DateUtil.yeatMonthDay(startTime,1));
                cabinetEnergyDto.setEndTime(DateUtil.yeatMonthDay(endTime,2));
            }
        }else{
            String endStr = DateUtil.date2HumanText(cabinetEnergyDto.getEndTime(), "yyyy-MM-dd");
            Date endTime = DateUtil.yeatMonthDay(endStr,2);
            cabinetEnergyDto.setEndTime(endTime);
        }

        List<CabinetEnergyDto> list = cabinetEnergyDao.getDayRecord(cabinetEnergyDto);
        Page<CabinetEnergyDto> pages = new Page<>();
        pages.setRecords(list);
        return PageUtil.buildPageData(pageable,list,pageable.getTotal());
    }




}
