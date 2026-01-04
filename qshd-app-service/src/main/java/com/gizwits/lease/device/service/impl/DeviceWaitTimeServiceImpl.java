package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.device.dto.DeviceWaitTimeDto;
import com.gizwits.lease.device.dto.DeviceWaitTimeQueryDto;
import com.gizwits.lease.device.entity.DeviceWaitTime;
import com.gizwits.lease.device.dao.DeviceWaitTimeDao;
import com.gizwits.lease.device.service.DeviceWaitTimeService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.notice.dto.NoticePageDto;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.TimeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-06-18
 */
@Service
public class DeviceWaitTimeServiceImpl extends ServiceImpl<DeviceWaitTimeDao, DeviceWaitTime> implements DeviceWaitTimeService {

    @Autowired
    private RedisService redisService;

    @Autowired
    private DeviceWaitTimeDao deviceWaitTimeDao;

    @Override
    public void setWaitingTime(String sno, Integer borrowAvail) {
        //等待时长需求，当可借数量为0时，查询缓存等待时间，有则不记录，无，则记录等待开始时间；
        // 当可借数量>0时，查询是否有缓存等待时间，有则更新一条数据，并清除redis缓存，没有则不记录
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date nowDate = new Date();
        if(borrowAvail <= 0){
            String cabinetNoBatteryTime = redisService.getCabinetNoBatteryTime(sno);
            if(Objects.isNull(cabinetNoBatteryTime)){
                redisService.cacheCabinetNoBatteryTime(sno,sdf.format(nowDate));
                DeviceWaitTime deviceWaitTime = new DeviceWaitTime();
                deviceWaitTime.setStartTime(nowDate);
                deviceWaitTime.setSno(sno);
                deviceWaitTime.insert();
            }
        } else {
            String cabinetNoBatteryTime = redisService.getCabinetNoBatteryTime(sno);
            if(Objects.nonNull(cabinetNoBatteryTime)){
                try {
                    Date startTime = sdf.parse(cabinetNoBatteryTime);
                    EntityWrapper<DeviceWaitTime> wrapper = new EntityWrapper<>();
                    wrapper.eq("sno",sno);
                    wrapper.orderBy("start_time",false);
                    wrapper.last("limit 1");
                    DeviceWaitTime deviceWaitTime = selectOne(wrapper);
                    if(Objects.isNull(deviceWaitTime.getEndTime())){
                        //去两个时间间隔的毫秒
                        long nowTime = nowDate.getTime();
                        long sTime = startTime.getTime();
                        long intervalLength = nowTime - sTime;
                        deviceWaitTime.setEndTime(nowDate);
                        deviceWaitTime.setIntervalLength(intervalLength);
                        deviceWaitTime.updateById();
                        //清除缓存可借电池为0时间
                        redisService.deleteCabinetNoBatteryTime(sno);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }

    }

    @Override
    public Page<DeviceWaitTimeDto> getPage(Pageable<DeviceWaitTimeQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        DeviceWaitTimeQueryDto dto = pageable.getQuery();
        EntityWrapper<DeviceWaitTime> wrapper = new EntityWrapper<>();
        wrapper.eq("sno",dto.getSno());
        Integer isAsc = dto.getIsAsc();
        boolean ase = true;

        if(Objects.nonNull(isAsc) && isAsc == 0){ //倒叙
            ase = false;
        }
        wrapper.orderBy(dto.getOrderByF(),ase);
        Page<DeviceWaitTime> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        List<DeviceWaitTime> records = page.getRecords();
        ArrayList<DeviceWaitTimeDto> list = new ArrayList<>();
        for(DeviceWaitTime dwt : records){
            DeviceWaitTimeDto dwtd = new DeviceWaitTimeDto();
            BeanUtils.copyProperties(dwt, dwtd);
            //计算等待时间
            String dayAndMinuteAndHour = null;
            Long intervalLength = dwt.getIntervalLength();
            if(Objects.nonNull(intervalLength)){
                dayAndMinuteAndHour = TimeUtils.getDayAndMinuteAndHour(intervalLength);
            }
            dwtd.setIntervalLengthStr(dayAndMinuteAndHour);
            list.add(dwtd);
        }
        Page<DeviceWaitTimeDto> dtoPage = PageUtil.buildPageData(pageable, list, page.getTotal());
        if(size != 10){
            dtoPage.setSize(size);
            dtoPage.setCurrent(current);
        }
        return dtoPage;
    }

    @Override
    public Page<DeviceWaitTimeDto> getPagExport(Pageable<DeviceWaitTimeQueryDto> pageable) {
        DeviceWaitTimeQueryDto dto = pageable.getQuery();
        Integer waitTimeMin = dto.getWaitTimeMin();
        Integer wartTimeMax = dto.getWaitTimeMax();
        if(Objects.nonNull(waitTimeMin)){
            dto.setWaitTimeMin(waitTimeMin * 60 * 1000); //转毫秒
        }
        if(Objects.nonNull(wartTimeMax)){
            dto.setWaitTimeMax(wartTimeMax * 60 * 1000);
        }
        Integer type = dto.getType();
        List<DeviceWaitTimeDto> list = null;
        if(type == 1){ //导出 统计数据
            list = deviceWaitTimeDao.getCountPagExport(pageable,dto);
        } else if (type == 0){ //导出记录
            list = deviceWaitTimeDao.getPagExport(pageable, dto);
        }
        for(DeviceWaitTimeDto dwt : list){
            //计算等待时间
            String dayAndMinuteAndHour = null;
            Long intervalLength = dwt.getIntervalLength();
            //将等待时间转秒
            if(Objects.nonNull(intervalLength)){
                dayAndMinuteAndHour = String.valueOf(intervalLength / 1000);
            }
            dwt.setIntervalLengthStr(dayAndMinuteAndHour);
        }
        Page<DeviceWaitTimeDto> dtoPage = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        return dtoPage;
    }

}
