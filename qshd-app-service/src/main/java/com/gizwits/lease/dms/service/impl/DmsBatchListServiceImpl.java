package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsBatchListMapper;
import com.gizwits.lease.dms.device.dto.DmsBatchListDto;
import com.gizwits.lease.dms.device.entity.DmsBatchList;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsOutStock;
import com.gizwits.lease.dms.device.entity.DmsReceive;
import com.gizwits.lease.dms.dto.RecordDto;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.IDmsBatchListService;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsOutStockService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.BatchListType;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.enums.OutStockStatus;
import com.gizwits.lease.enums.OutStockType;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 批次列表 业务实现类
 */
@Service
public class DmsBatchListServiceImpl extends ServiceImpl<DmsBatchListMapper,DmsBatchList> implements IDmsBatchListService {

    @Autowired
    private DmsBatchListMapper dmsBatchListMapper;

    @Autowired
    private DmsReceiveServiceImpl dmsReceiveService;

    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private IDmsBatchListService dmsBatchListService;

    @Autowired
    private IDmsOutStockService dmsOutStockService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Override
    public Page<DmsBatchListDto> batchBatteryPage(Pageable<RecordDto> pageable) {
        RecordDto recordDto = pageable.getQuery();
        List<DmsBatchListDto> lifeRecords = dmsBatchListMapper.batchBatteryPage(recordDto);
        for(DmsBatchListDto dmsBatchListDto : lifeRecords){
            String desc = BatteryStatus.batteryStatusDescription(dmsBatchListDto.getBatteryStatus());
            dmsBatchListDto.setBatteryStatusDesc(desc);
            dmsBatchListDto.setOutStatusDesc(OutStockStatus.getDesc(dmsBatchListDto.getOutStatus()));
            dmsBatchListDto.setOutTypeDesc(OutStockType.getDesc(dmsBatchListDto.getOutType()));
            dmsBatchListDto.setStatusDesc(IsTrueEnum.getDesc(dmsBatchListDto.getStatus()));
        }
        return PageUtil.buildPageData(pageable,lifeRecords,lifeRecords.size());
    }

    @Override
    public boolean revoke(DmsBatchList dmsBatchList) {
        dmsBatchList = dmsBatchListService.selectById(dmsBatchList.getId());

        //出库方记录删除
        DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                .eq("bar_code",dmsBatchList.getBarCode())
                .eq("circulation_batch",dmsBatchList.getBatch())
                .eq("depot_id",dmsBatchList.getDepotId())
                .eq("type",BatchListType.OUT_OF_STOCK.getCode()));
        if(Objects.nonNull(batchList)){
            dmsBatchListService.deleteById(batchList);
        }

        //入库方记录删除
        DmsBatchList outBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("bar_code",dmsBatchList.getBarCode())
                        .eq("circulation_batch",dmsBatchList.getBatch())
                        .eq("depot_id",dmsBatchList.getReceiverId())
//                .eq("type",BatchListType.WAREHOUSING.getCode())
        );
        if(Objects.nonNull(outBatchList)){
            dmsBatchListService.deleteById(outBatchList);
            DmsReceive dmsReceive = dmsReceiveService.selectOne(new EntityWrapper<DmsReceive>()
                    .eq("batch",outBatchList.getBatch()));
            if(Objects.nonNull(dmsReceive)){
                List<DmsBatchList> lists = dmsBatchListService.selectList(new EntityWrapper<DmsBatchList>()
                        .eq("batch",dmsReceive.getBatch())
                        .eq("depot_id",dmsReceive.getDepotId()));
                if(lists.size() == 0){
                    dmsReceiveService.deleteById(dmsReceive);
                    DmsOutStock dmsOutStock = dmsOutStockService.selectOne(new EntityWrapper<DmsOutStock>()
                            .eq("batch",dmsReceive.getOutBatch())
                            .eq("depot_id",batchList.getDepotId()));
                    dmsOutStockService.deleteById(dmsOutStock);
                }
            }
        }
        DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>()
                .eq("batch",dmsBatchList.getBatch())
                .eq("bar_code",dmsBatchList.getBarCode()));
        if(Objects.nonNull(dmsBattery)){
            dmsBattery.setBatch(dmsBatchList.getCirculationBatch());
            dmsBatteryService.updateById(dmsBattery);
        }

        dmsBatchList.setOutStatus(null);
        dmsBatchList.setOutType(null);
        dmsBatchList.setReceiver(null);
        dmsBatchList.setReceiverId(null);
        return dmsBatchListService.updateById(dmsBatchList);
    }

    @Override
    public Page<DmsBatchListDto> retrunBatchBatteryPage(Pageable<RecordDto> pageable) {
        RecordDto recordDto = pageable.getQuery();
        return dmsBatchListMapper.retrunBatchBatteryPage(recordDto);
    }


}
