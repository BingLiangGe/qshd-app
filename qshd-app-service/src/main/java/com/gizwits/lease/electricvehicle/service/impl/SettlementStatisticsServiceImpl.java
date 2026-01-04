package com.gizwits.lease.electricvehicle.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.dao.RegressionStatisticsDao;
import com.gizwits.lease.electricvehicle.dao.SettlementStatisticsDao;
import com.gizwits.lease.electricvehicle.entity.RegressionStatistics;
import com.gizwits.lease.electricvehicle.entity.SettlementStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;
import com.gizwits.lease.electricvehicle.service.ElectricVehicleService;
import com.gizwits.lease.electricvehicle.service.EnterpriseService;
import com.gizwits.lease.electricvehicle.service.SettlementStatisticsService;
import com.gizwits.lease.enums.PointEnum;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Service
public class SettlementStatisticsServiceImpl extends ServiceImpl<SettlementStatisticsDao,SettlementStatistics> implements SettlementStatisticsService {
    @Autowired
    private SettlementStatisticsDao settlementStatisticsDao;

    @Autowired
    private RegressionStatisticsDao regressionStatisticsDao;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private ElectricVehicleService electricVehicleService;


    @Override
    public Page<RegressionStatisticsDto> countList(Pageable<SettlementStatistics> queryPageable) {
        //TODO 分组取到月份
        List<SettlementStatistics> ssl = settlementStatisticsDao.countList();
        List<RegressionStatisticsDto> regressionStatisticsDtos = new ArrayList<>();
        for(SettlementStatistics ss:ssl){
            //TODO 取到每月下的商户
            List<SettlementStatistics> settlementStatisticsList = settlementStatisticsDao.selectList(new EntityWrapper<SettlementStatistics>().like("month", DateUtil.date2HumanText(ss.getMonth(), "yyyy-MM")));
            Integer totalVehicle = 0;
            Integer totalUsage = 0;
            Integer status = 0;
            Integer returnTotalVehicle = 0;
            Date mothe = null;
            //TODO 判断当前状态
            for(SettlementStatistics settlementStatistics : settlementStatisticsList){
                totalVehicle +=settlementStatistics.getTotalVehicle();
                RegressionStatisticsDto queryRg = new RegressionStatisticsDto();
                Date month = settlementStatistics.getMonth();
//                queryRg.setEnterpriseId(settlementStatistics.getEnterpriseId());
//                if(month != null){
//                    queryRg.setMt(DateUtil.date2HumanText(month,"yyyy-MM"));
//                }
                Integer tu = electricVehicleService.lastUseElectricVehicle(settlementStatistics.getEnterpriseId());
                if(Objects.isNull(tu)){
                    tu = 0;
                }
                totalUsage += tu ;
                mothe = settlementStatistics.getMonth();
                RegressionStatisticsDto rd = new RegressionStatisticsDto();
                rd.setMt(DateUtil.date2HumanText(settlementStatistics.getMonth(), "yyyy-MM"));
                rd.setEnterpriseId(settlementStatistics.getEnterpriseId());
                List<RegressionStatistics> regressionStatisticsList = regressionStatisticsDao.getLikeByMonth(rd);
                returnTotalVehicle += regressionStatisticsList.size();
                for(RegressionStatistics regressionStatistics : regressionStatisticsList){
                    if(regressionStatistics.getPointStatus().equals(PointEnum.PAYMENTUNDETERMINED)){
                        status = regressionStatistics.getPointStatus();
                        break;
                    }else{
                        status = regressionStatistics.getPointStatus();
                    }
                }
            }
            RegressionStatisticsDto regressionStatisticsDto = new RegressionStatisticsDto();
            regressionStatisticsDto.setMonth(mothe);
            regressionStatisticsDto.setTotalVehicle(totalVehicle>0?totalVehicle:0);
            regressionStatisticsDto.setTotalUsage(totalUsage>0?totalUsage:0);
            regressionStatisticsDto.setReturnTotalVehicle(returnTotalVehicle>0?returnTotalVehicle:0);
            regressionStatisticsDto.setStatus(status);
            regressionStatisticsDtos.add(regressionStatisticsDto);
        }

        return PageUtil.buildPageData(queryPageable,regressionStatisticsDtos,queryPageable.getTotal());
    }

    @Override
    public Page<RegressionStatisticsDto> countListByMonth(Pageable<RegressionStatisticsDto> queryPageable) {
        List<SettlementStatistics> settlementStatisticsList = settlementStatisticsDao.listBymt(queryPageable.getQuery());
        List<RegressionStatisticsDto> regressionStatisticsDtos = new ArrayList<>();
        for (SettlementStatistics settlementStatistics : settlementStatisticsList) {
            RegressionStatisticsDto regressionStatisticsDto = new RegressionStatisticsDto();
            regressionStatisticsDto.setMonth(settlementStatistics.getMonth());
            regressionStatisticsDto.setTotalVehicle(settlementStatistics.getTotalVehicle()>0?settlementStatistics.getTotalVehicle():0);

            RegressionStatisticsDto queryRg = new RegressionStatisticsDto();
            Date month = regressionStatisticsDto.getMonth();
            queryRg.setEnterpriseId(settlementStatistics.getEnterpriseId());
            if(month != null){
                queryRg.setMt(DateUtil.date2HumanText(month,"yyyy-MM"));
            }
            Integer totaUsage = regressionStatisticsDao.list(queryRg).size();
            regressionStatisticsDto.setTotalUsage(totaUsage>0?totaUsage:0);
            regressionStatisticsDto.setEnterpriseId(settlementStatistics.getEnterpriseId()>0?settlementStatistics.getEnterpriseId():0);
            regressionStatisticsDto.setAffiliatedEnterprises(enterpriseService.selectById(settlementStatistics.getEnterpriseId()).getName());
            List<RegressionStatistics> regressionStatisticsList = regressionStatisticsDao.selectList(new EntityWrapper<RegressionStatistics>()
                    .eq("enterprise_id", settlementStatistics.getEnterpriseId())
                    .like("point_time", DateUtil.date2HumanText(settlementStatistics.getMonth(), "yyyy-MM"))
                    .eq("point_status",PointEnum.REBATE.getCode()));
            regressionStatisticsDto.setReturnTotalVehicle(regressionStatisticsList.size());
            Integer status = 0;
            for (RegressionStatistics regressionStatistics : regressionStatisticsList) {
                if (regressionStatistics.getPointStatus().equals(PointEnum.PAYMENTUNDETERMINED)) {
                    status = regressionStatistics.getPointStatus();
                    break;
                } else {
                    status = regressionStatistics.getPointStatus();
                }
            }
            regressionStatisticsDto.setStatus(status);
            regressionStatisticsDtos.add(regressionStatisticsDto);
        }
        //过滤
        if(queryPageable.getQuery().getStatus() != null){
            if(queryPageable.getQuery().getStatus().equals(PointEnum.REBATE.getCode())){
                regressionStatisticsDtos = regressionStatisticsDtos.stream().filter((RegressionStatisticsDto rs)
                        -> !rs.getStatus().equals(PointEnum.PAYMENTUNDETERMINED.getCode())).collect(Collectors.toList());
            }else{
                regressionStatisticsDtos = regressionStatisticsDtos.stream().filter((RegressionStatisticsDto rs)
                        -> rs.getStatus().equals(PointEnum.PAYMENTUNDETERMINED.getCode())).collect(Collectors.toList());
            }

        }
        return PageUtil.buildPageData(queryPageable, regressionStatisticsDtos, queryPageable.getTotal());
    }
}
