package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.dao.DeviceBatteryDao;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dao.DmsBatteryMapper;
import com.gizwits.lease.dms.device.entity.DeviceBattery;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsSupplier;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.dms.entity.DmsBatteryStatistic;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.DeviceBatteryService;
import com.gizwits.lease.dms.service.DmsBatteryStatisticService;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsSupplierService;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.stat.vo.StatLocationVo;
import com.gizwits.lease.utils.CalendarUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class DeviceBatteryServiceImpl extends ServiceImpl<DeviceBatteryDao,DeviceBattery> implements DeviceBatteryService{


    @Autowired
    private IDmsBatteryService dmsBatteryService;
    @Autowired
    private DmsBatteryMapper batteryDao;
    @Autowired
    private DeviceBatteryDao deviceBatteryDao;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceDao deviceDao;
    @Autowired
    private DmsBatteryStatisticService dmsBatteryStatisticService;

    @Override
    public BatteryStatDataDto getIndexBatteryData(IndexDataQueryDto indexDataQueryDto) {

        BatteryStatDataDto dto = new BatteryStatDataDto();
        /** 电池总数 */
        //在册电池资产总数，含：入库、BD暂存、换电柜中、订单中、返厂、丢失未注销
        Integer batteryTotal = dmsBatteryService.getCountByCityAndDepotId(indexDataQueryDto);
        dto.setBatteryTotal(batteryTotal);

        /** 活跃电池数 */
        Integer activeBattery = dmsBatteryService.getActiveBattery(indexDataQueryDto);
        dto.setActiveBattery(activeBattery);

        /** 故障电池  */
//        int faultBattery = dmsBatteryService.selectCount(wrapper.eq("status", BatteryStatus.RECLAIM.getCode()));
        Integer fault = dmsBatteryService.getFault(indexDataQueryDto);
        dto.setFaultBattery(fault);

        /** 累计回收电池数 */
        Integer reclaim = dmsBatteryService.getReclaim(indexDataQueryDto);
        dto.setRecoveryBattery(reclaim);

        /** 累计丢失电池 */
        int lostBattery = dmsBatteryService.getLoss(indexDataQueryDto);
        dto.setLostBattery(lostBattery);

        return dto;
    }

    @Override
    public HashMap<String, Object> dropdownBox() {
        //city  地区 //dto  商家
        HashMap<String,Object> map = new HashMap<>();
        List<String> citys = batteryDao.getCity();
        // 代理商、运营商、boliwei账号、供应商、租赁商
        List<IndexDropDownBoxDto> list = deviceBatteryDao.getBusiness();
        map.put("city",citys);
        map.put("dto",list);
        return map;
    }

    @Override
    public List<BatteryFanChartDto> getBatteryStateDistributionData(IndexDataQueryDto indexDataQueryDto) {
        double batteryTotal = dmsBatteryService.getCountByCityAndDepotId(indexDataQueryDto); //总
        Integer activeBattery = dmsBatteryService.getActiveBattery(indexDataQueryDto); //活跃电池
        Integer reclaim = dmsBatteryService.getReclaim(indexDataQueryDto); //回收电池
        Integer fault = dmsBatteryService.getFault(indexDataQueryDto); //故障电池
        int loseBattery = dmsBatteryService.getLoss(indexDataQueryDto); //丢失电池
        List<BatteryFanChartDto> list = new ArrayList<>();
        //故障电池
        BatteryFanChartDto activeDto = new BatteryFanChartDto();
        activeDto.setTitleName("活跃电池");
        activeDto.setBatteryNumber(activeBattery);
        String activeRatioStr = countRatio(activeBattery, batteryTotal);
        activeDto.setProportion(activeRatioStr);
        list.add(activeDto);

        BatteryFanChartDto reclaimDto = new BatteryFanChartDto();
        reclaimDto.setTitleName("回收电池");
        reclaimDto.setBatteryNumber(reclaim);
        String reclaimRatioStr = countRatio(reclaim, batteryTotal);
        reclaimDto.setProportion(reclaimRatioStr);
        list.add(reclaimDto);

        BatteryFanChartDto faultDto = new BatteryFanChartDto();
        faultDto.setTitleName("故障电池");
        faultDto.setBatteryNumber(fault);
        String faultRatioStr = countRatio(fault, batteryTotal);
        faultDto.setProportion(faultRatioStr);
        list.add(faultDto);

        BatteryFanChartDto loseDto = new BatteryFanChartDto();
        loseDto.setTitleName("丢失电池");
        loseDto.setBatteryNumber(loseBattery);
        String loseRatioStr = countRatio(loseBattery, batteryTotal);
        loseDto.setProportion(loseRatioStr);
        list.add(loseDto);
        return list;
    }

    @Override
    public List<BatteryStateVo> getBatteryStateDistributionListData(IndexDataQueryDto indexDataQueryDto) {

        Date startTime;
        Date endTime;
        if(Objects.isNull(indexDataQueryDto)){ //没有参数，就取当前时间一个月的数据
            indexDataQueryDto = new IndexDataQueryDto();
            endTime = new Date();
            startTime = CalendarUtils.getNextMonth(endTime, -1);
        } else {
            startTime = indexDataQueryDto.getBeginTime();
            endTime = indexDataQueryDto.getEndTime();
            if(Objects.isNull(startTime) && Objects.isNull(endTime)){
                endTime = new Date();
                startTime = CalendarUtils.getNextMonth(endTime, -1);
            } else if (Objects.isNull(startTime)){
                startTime = CalendarUtils.getNextMonth(endTime, -1);
            } else  if (Objects.isNull(endTime)) {
                endTime = CalendarUtils.getNextMonth(startTime, 1);
            }
        }

        //返回前端想要的格式
        ArrayList<BatteryStateVo> batteryPositionDtos = new ArrayList<>();
        BatteryStateVo activeVo = new BatteryStateVo();
        activeVo.setTitleName("激活电池");
        BatteryStateVo faultVo = new BatteryStateVo();
        faultVo.setTitleName("故障电池");
        BatteryStateVo reclaimVo = new BatteryStateVo();
        reclaimVo.setTitleName("回收电池");
        List<BatteryStateDto> activeDtos = new ArrayList<>();
        List<BatteryStateDto> faultDtos = new ArrayList<>();
        List<BatteryStateDto> reclaimDtos = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calBegin = Calendar.getInstance();
        calBegin.setTime(startTime);
        calBegin.add(Calendar.DAY_OF_MONTH , -1);
        Date conditionTime = calBegin.getTime();
        calBegin.setTime(endTime);

        while (conditionTime.before(calBegin.getTime())) {
            BatteryStateDto activeDto = new BatteryStateDto();
            BatteryStateDto faultDto = new BatteryStateDto();
            BatteryStateDto reclaimDto = new BatteryStateDto();
            indexDataQueryDto.setBeginTime(startTime);
            indexDataQueryDto.setEndTime(calBegin.getTime());
            //从startTime开始，endTime结束的累计数据
            Integer activeBattery = dmsBatteryService.getActiveBattery(indexDataQueryDto); //活跃电池
            Integer fault = dmsBatteryService.getFault(indexDataQueryDto); //故障电池
            Integer reclaim = dmsBatteryService.getReclaim(indexDataQueryDto); //回收电池
            activeDto.setCount(activeBattery);
            faultDto.setCount(fault);
            reclaimDto.setCount(reclaim);

            activeDto.setTime(sdf.format(calBegin.getTime()));
            faultDto.setTime(sdf.format(calBegin.getTime()));
            reclaimDto.setTime(sdf.format(calBegin.getTime()));

            activeDtos.add(activeDto);
            faultDtos.add(faultDto);
            reclaimDtos.add(reclaimDto);

            calBegin.add(Calendar.DAY_OF_MONTH , -1);
        }
        activeVo.setList(activeDtos);
        faultVo.setList(faultDtos);
        reclaimVo.setList(reclaimDtos);
        batteryPositionDtos.add(activeVo);
        batteryPositionDtos.add(faultVo);
        batteryPositionDtos.add(reclaimVo);
        return batteryPositionDtos;
    }

    private String countRatio(int divisor, double total){
        if(total == 0){
            return "0.00%";
        }
        DecimalFormat df = new DecimalFormat("0.00");
        double activeBatteryProportion = divisor / total * 100;
        String activeBatteryRatio = df.format(activeBatteryProportion) + "%";
        return activeBatteryRatio;
    }

//    @Override
//    public List<PositionDto> getBatteryGeographyData(IndexDataQueryDto indexDataQueryDto) {
//        List<PositionDto> batteryGeographyData = dmsBatteryService.getBatteryGeographyData(indexDataQueryDto);
//        return batteryGeographyData;
//    }

    @Override
    public List<BatteryPositionDto> getBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto) {
        //总电池数
        double batteryTotal = (double)dmsBatteryService.getCountByCityAndDepotId(indexDataQueryDto);
        List<BatteryPositionDto> list = dmsBatteryService.getBatteryGeographyListData(indexDataQueryDto);
        //计算百分比
        for(BatteryPositionDto dto : list){
            Integer batteryCount = dto.getBatteryCount();
            String ratio = countRatio(batteryCount, batteryTotal);
            dto.setRatio(ratio);
        }

        return list;
    }


    @Override
    public List<BatteryPositionDto> getProvinceBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto) {
        double batteryTotal = (double)dmsBatteryService.getCountByCityAndDepotId(indexDataQueryDto);
        List<BatteryPositionDto> list = dmsBatteryService.getProvinceBatteryGeographyListData(indexDataQueryDto);
        //计算百分比
        for(BatteryPositionDto dto : list){
            Integer batteryCount = dto.getBatteryCount();
            String ratio = countRatio(batteryCount, batteryTotal);
            dto.setRatio(ratio);
        }
        return list;
    }

    @Override
    public List<GeographyPositionDto> getCabinetGeographyData(IndexDataQueryDto indexDataQueryDto) {
        List<GeographyPositionDto> dtos = deviceService.getCabinetGeographyData(indexDataQueryDto);
        return dtos;
    }

    @Override
    public List<BatteryPositionDto> getCabinetGeographyListData(IndexDataQueryDto indexDataQueryDto) {
        List<BatteryPositionDto> list = deviceDao.getCabinetGeographyListData(indexDataQueryDto);
        double total = (double)deviceDao.getActivateCabinetTotal(indexDataQueryDto);
        DecimalFormat df = new DecimalFormat("0.00");
        for(BatteryPositionDto dto : list){
            Integer batteryCount = dto.getBatteryCount();
            String ratio = countRatio(batteryCount, total);
            dto.setRatio(ratio);
        }
        return list;
    }

    @Override
    public List<BatteryFanChartDto> getDepreciation(IndexDataQueryDto indexDataQueryDto) {   //计算剩余时长
        //map 的key剩余寿命--月、map的value--电池数量
        //1、2、3-6、6-12、12-18、18-24、>24  使用时长不足一个月记0个月，大于一个月小于2个月记2个月，以此类推
        List<DepreciationBatteryDto> listDto = batteryDao.getDepreciation(indexDataQueryDto);
        Integer batteryTotal = dmsBatteryService.getCountByCityAndDepotId(indexDataQueryDto);
        ArrayList<BatteryFanChartDto> list = new ArrayList<>();
        int count0 = 0;
        int count6 = 0;
        int count12 = 0;
        int count18 = 0;
        int count24 = 0;
        int countMax = 0;
        for(DepreciationBatteryDto dto : listDto){
            Integer month = dto.getMonth();
            Integer number = dto.getNumber();
            if(Objects.isNull(month)){  // 有life为null情况，跳过
                continue;
            }

            if(month <= 0){
                count0 += number;
            } else if(month <= 3){
                BatteryFanChartDto batteryFanChartDto = new BatteryFanChartDto();
                batteryFanChartDto.setTitleName(month + "个月");
                batteryFanChartDto.setBatteryNumber(number);
                String ratio = countRatio(number, (double) batteryTotal) ;
                batteryFanChartDto.setProportion(ratio);
                list.add(batteryFanChartDto);
            } else if (month <= 6){
                count6 += number;
            } else if (month <= 12){
                count12 += number;
            } else if (month <= 18){
                count18 += number;
            } else if (month <= 24){
                count24 += number;
            } else {   // > 24
                countMax += number;
            }
        }
        String ratio0 = countRatio(count0, (double) batteryTotal) ;
        String ratio6 = countRatio(count6, (double) batteryTotal) ;
        String ratio12 = countRatio(count12, (double) batteryTotal) ;
        String ratio18 = countRatio(count18, (double) batteryTotal) ;
        String ratio24 = countRatio(count24, (double) batteryTotal) ;
        String ratioMax = countRatio(countMax, (double) batteryTotal) ;

        list.add(new BatteryFanChartDto("0个月",count0,ratio0));
        list.add(new BatteryFanChartDto("3-6个月",count6,ratio6));
        list.add(new BatteryFanChartDto("6-12个月",count12,ratio12));
        list.add(new BatteryFanChartDto("12-18个月",count18,ratio18));
        list.add(new BatteryFanChartDto("18-24个月",count24,ratio24));
        list.add(new BatteryFanChartDto("大于24个月",countMax,ratioMax));
        return list;
    }

    @Override
    public List<BatteryStateVo> getFaultBatteryTrendListData(IndexDataQueryDto indexDataQueryDto) {
        Date startTime;
        Date endTime;
        if(Objects.isNull(indexDataQueryDto)){ //没有参数，就取当前时间一个月的数据
            indexDataQueryDto = new IndexDataQueryDto();
            endTime = new Date();
            startTime = CalendarUtils.getNextMonth(endTime, -1);
        } else {
            startTime = indexDataQueryDto.getBeginTime();
            endTime = indexDataQueryDto.getEndTime();
            if(Objects.isNull(startTime) && Objects.isNull(endTime)){
                endTime = new Date();
                startTime = CalendarUtils.getNextMonth(endTime, -1);
            } else if (Objects.isNull(startTime)){
                startTime = CalendarUtils.getNextMonth(endTime, -1);
            } else  if (Objects.isNull(endTime)) {
                endTime = CalendarUtils.getNextMonth(startTime, 1);
            }
        }

        List<DmsBatteryStatistic> dmsBatteryStatistics = dmsBatteryStatisticService.selectList(
                new EntityWrapper<DmsBatteryStatistic>()
                        .le("ctime", endTime)
                        .ge("ctime", startTime)
                        .orderBy("ctime",false)
        );
        ArrayList<BatteryStateVo> batteryStateVos = new ArrayList<>();
        BatteryStateVo totalVo = new BatteryStateVo();
        totalVo.setTitleName("电池总数");
        BatteryStateVo faultVo = new BatteryStateVo();
        faultVo.setTitleName("新增电池数");
        BatteryStateVo addVo = new BatteryStateVo();
        addVo.setTitleName("故障电池数");
        BatteryStateVo loseVo = new BatteryStateVo();
        loseVo.setTitleName("丢失电池数");
        BatteryStateVo faultRatioVo = new BatteryStateVo();
        faultRatioVo.setTitleName("电池故障率");
        List<BatteryStateDto> totalDtos = new ArrayList<>();
        List<BatteryStateDto> faultDtos = new ArrayList<>();
        List<BatteryStateDto> addDtos = new ArrayList<>();
        List<BatteryStateDto> loseDtos = new ArrayList<>();
        List<BatteryStateDto> faultRatioDtos = new ArrayList<>();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        for(DmsBatteryStatistic dbs : dmsBatteryStatistics){
            Date citme = dbs.getCtime();
            String formatTime = format.format(citme);
            Integer total = dbs.getTotal();
            Integer faultCount = dbs.getFaultCount();
            Integer loseCount = dbs.getLoseCount();
            Integer newAdd = dbs.getNewAdd();
            Double faultRatio = dbs.getFaultRatio();
            BatteryStateDto totalDto = new BatteryStateDto();
            totalDto.setTime(formatTime);
            totalDto.setCount(total);
            BatteryStateDto faultDto = new BatteryStateDto();
            faultDto.setTime(formatTime);
            faultDto.setCount(newAdd);
            BatteryStateDto addDto = new BatteryStateDto();
            addDto.setTime(formatTime);
            addDto.setCount(faultCount);
            BatteryStateDto loseDto = new BatteryStateDto();
            loseDto.setTime(formatTime);
            loseDto.setCount(loseCount);
            BatteryStateDto faultRatioDto = new BatteryStateDto();
            faultRatioDto.setTime(formatTime);
            faultRatioDto.setCount(faultRatio);

            totalDtos.add(totalDto);
            faultDtos.add(faultDto);
            addDtos.add(addDto);
            loseDtos.add(loseDto);
            faultRatioDtos.add(faultRatioDto);

        }
        totalVo.setList(totalDtos);
        faultVo.setList(faultDtos);
        addVo.setList(addDtos);
        loseVo.setList(loseDtos);
        faultRatioVo.setList(faultRatioDtos);
        batteryStateVos.add(totalVo);
        batteryStateVos.add(faultVo);
        batteryStateVos.add(addVo);
        batteryStateVos.add(loseVo);
        batteryStateVos.add(faultRatioVo);

        return batteryStateVos;
    }
}
