package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.device.dao.ElectricalRecordingDao;
import com.gizwits.lease.device.entity.CabinetEnergy;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.ElectricalRecording;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.ICabinetEnergyService;
import com.gizwits.lease.device.service.IElectricalRecordingService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.util.SpecialProduct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 用电结算记录Service实现类
 */
@Service
public class ElectricalRecordingServiceImpl extends ServiceImpl<ElectricalRecordingDao, ElectricalRecording> implements IElectricalRecordingService  {

    @Autowired
    private ElectricalRecordingDao electricalRecordingDao;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ICabinetEnergyService cabinetEnergyService;

    @Autowired
    private DeviceService deviceService;


    @Override
    public Page<ElectricalRecording> getStatisticalRecords(Pageable<ElectricalRecording> pageable) {
        ElectricalRecording electricalRecording = pageable.getQuery();
        Device device = deviceService.selectById(electricalRecording.getSno());
        EntityWrapper<ElectricalRecording> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("mac",device.getMac());
        entityWrapper.orderBy("ctime",false);
        //获取用电记录统计记录
        List<ElectricalRecording> electricalRecordingList = electricalRecordingDao.selectList(entityWrapper);

        List<ElectricalRecording> recordingList = new ArrayList<>();

        //丛redis里面取到柜子使用的最大电量
        BoliweiHeartAParam heartAParam = null;
        BigDecimal energy = null;
        JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, device.getMac());
        if(!Objects.isNull(status)){
            heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
            //最大电量
            energy = heartAParam.getEnergy();
        }
        ElectricalRecording recording = new ElectricalRecording();
        recording.setCtime(new Date());
        recording.setElectricity(energy);
        recording.setMac(device.getMac());
        recording.setNewest(true);
        recording.setSno(electricalRecording.getSno());
        //如果没有用电记录表示他还未被统计过 从他最初开始的时间计算
        if(electricalRecordingList.size() <= 0 ){
            electricalRecordingList = new ArrayList<>();
            EntityWrapper<CabinetEnergy> energyEntityWrapper = new EntityWrapper<>();
            energyEntityWrapper.eq("mac",device.getMac());
            energyEntityWrapper.orderBy("ctime",true);
            CabinetEnergy cabinetEnergy = cabinetEnergyService.selectOne(energyEntityWrapper);
            recording.setSection(DateUtil.dateRange(cabinetEnergy.getCtime(),new Date()));
            recording.setUseElectricity(energy);
            electricalRecordingList.add(recording);
        }else{
            //否则取到最近的一条统计记录 在他之前添加一条当前时间到上一条统计记录的记录
            EntityWrapper<ElectricalRecording> energyEntityWrapper = new EntityWrapper<>();
            energyEntityWrapper.eq("mac",device.getMac());
            energyEntityWrapper.orderBy("ctime",false);
            List<ElectricalRecording> list = electricalRecordingDao.selectList(energyEntityWrapper);
            ElectricalRecording er = list.get(0);
            recording.setSection(DateUtil.dateRange(er.getCtime(),new Date()));
            recording.setUseElectricity(energy.subtract(er.getElectricity()));
            electricalRecordingList.add(0,recording);
        }
        return PageUtil.buildPageData(pageable,electricalRecordingList,pageable.getTotal());
    }

    @Override
    public ElectricalRecording saveElectricalRecording(ElectricalRecording electricalRecording) {
        electricalRecording.setCtime(new Date());
        electricalRecording.setNewest(false);
        electricalRecordingDao.insert(electricalRecording);
        return electricalRecording;
    }
}
