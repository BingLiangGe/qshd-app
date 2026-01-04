package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsOutStockMapper;
import com.gizwits.lease.dms.device.dto.OutSockDto;
import com.gizwits.lease.dms.device.dto.OutSockReturnDto;
import com.gizwits.lease.dms.device.dto.ScanBatteryResultDto;
import com.gizwits.lease.dms.device.entity.*;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BatteryLogUtil;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.NumberUtil;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 出库业务实现类
 */
@Service
public class DmsOutStockServiceImpl extends ServiceImpl<DmsOutStockMapper,DmsOutStock> implements IDmsOutStockService {

    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Autowired
    private DmsOutStockMapper dmsOutStockMapper;

    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private IDmsDepotService dmsDepotService;

    @Autowired
    private IDmsBatchListService dmsBatchListService;

    @Autowired
    private IDmsReceiveService dmsReceiveService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IDmsPlanImgService dmsPlanImgService;

    @Autowired
    private IDmsSupplierService dmsSupplierService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private IDmsBatteryLifeRecordService batteryLifeRecordService;

    @Override
    public List<ScanBatteryResultDto> outSock(OutSockDto outSockDto) {
        DmsUser userOperator = dmsUserService.getCurrentUser();
        String[] batchs = outSockDto.getBatchs();  //批次数组
        Integer type = outSockDto.getType();        //出库类型
        Integer receiving = outSockDto.getReceiving();//接收方
        String[] barCodes = outSockDto.getBraCodes(); //电池条码数组

        //计划id
        Integer planId = null;
        //计划名称
        String planName = null;

        //供应商id
        Integer supplierId = null;
        //供应商名称
        String supplierName = null;


        boolean result = false;
        String failDesc;
        List<ScanBatteryResultDto> list = new ArrayList<>();

        Integer actualNumber = 0;
        Integer planNum = 0;

        String userName = "";
        Integer userId = null;
        if(type.equals(OutStockType.OUTBOUND_OPERATION.getCode())){
            DmsUser dmsUser = dmsUserService.selectById(receiving);
            userId = dmsUser.getId();
            userName = dmsUser.getUsername();
        }else if(type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())){
            if(userOperator.getTerminal().equals(TerminalEnums.WEB.getCode())){
                DmsDepot dmsDepot = dmsDepotService.selectById(receiving);
                userId = dmsDepot.getId();
                userName = dmsDepot.getDepotName();
            }else{
                DmsSupplier dmsSupplier = dmsSupplierService.selectById(receiving);
                userId = dmsSupplier.getId();
                userName = dmsSupplier.getAbbreviation();
            }
        }else{
            // 验证是否出库分仓给自己
            if(userOperator.getDepotId().equals(receiving)){
                LeaseException.throwSystemException(LeaseExceEnums.OWNED);
            }
            DmsDepot dmsDepot = dmsDepotService.selectById(receiving);
            userId = dmsDepot.getId();
            userName = dmsDepot.getDepotName();


        }

        Integer depotId =  userOperator.getDepotId();
        String outbatch;
        String batch = "";
        DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
        if(type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())){
            String code = "";
            //如果是总仓
            if(dmsDepot.getDepotType() == 0){
                code = "RO";
            }else{
                code = "BO";
            }
            String outbat = code+ DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
            Integer outnum = redisService.getDmsBatch(outbat+depotId) == null ? 0:redisService.getDmsBatch(outbat+depotId);
            String outkey = outbat+depotId.toString();
            redisService.cacheDmsBatch(outkey,outnum+1);
            outbatch = outbat + NumberUtil.threeNumber(outnum);

            String bat = "T"+ DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
            Integer num = redisService.getDmsBatch(bat+receiving) == null ? 0:redisService.getDmsBatch(bat+receiving);
            String key = bat+receiving.toString();
            redisService.cacheDmsBatch(key,num+1);
            batch = bat + NumberUtil.threeNumber(num);
        }else if(type.equals(OutStockType.SEPARATE_WAREHOUSE.getCode())){
            String code = "TO";
            String outbat = code+ DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
            Integer outnum = redisService.getDmsBatch(outbat+depotId) == null ? 0:redisService.getDmsBatch(outbat+depotId);
            String outkey = outbat+depotId.toString();
            redisService.cacheDmsBatch(outkey,outnum+1);
            outbatch = outbat + NumberUtil.threeNumber(outnum);

            String bat = "S"+ DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
            Integer num = redisService.getDmsBatch(bat+receiving) == null ? 0:redisService.getDmsBatch(bat+receiving);
            String key = bat+receiving.toString();
            redisService.cacheDmsBatch(key,num+1);
            batch = bat + NumberUtil.threeNumber(num);
        }else {
            String code = "SO";
            String outbat = code+ DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
            Integer outnum = redisService.getDmsBatch(outbat+depotId) == null ? 0:redisService.getDmsBatch(outbat+depotId);
            String outkey = outbat+depotId.toString();
            redisService.cacheDmsBatch(outkey,outnum+1);
            outbatch = outbat + NumberUtil.threeNumber(outnum);
        }

        //选码出库
        if(batchs != null && batchs.length != 0){
            for(String bh : batchs){
                List<DmsBatchList> lists = dmsBatchListService.selectList(new EntityWrapper<DmsBatchList>()
                        .eq("batch",bh)
                        .eq("status", IsTrueEnum.TRUE.getCode())
                        .eq("depot_id",userOperator.getDepotId()));
                // 的到计划 供应商
                if(lists.size() > 0 && supplierId == null && planId == null && supplierName == null && planName == null){
                    DmsReceive dmsReceive = dmsReceiveService.selectOne(new EntityWrapper<DmsReceive>()
                            .eq("batch",bh).eq("depot_id",depotId));
                    planId = dmsReceive.getPlanId();
                    planName = dmsReceive.getPlanName();
                    supplierId = dmsReceive.getSupplierId();
                    supplierName = dmsReceive.getSupplierName();
                }
                for(DmsBatchList dmsBatchList : lists){
                    failDesc = "";
                    result = true;
                    DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                            .eq("bar_code",dmsBatchList.getBarCode())
//                            .eq("status",IsTrueEnum.FALSE.getCode())
                            .eq("type",BatchListType.OUT_OF_STOCK.getCode())
                            .eq("circulation_batch",dmsBatchList.getBatch())
                    );
                    DmsBatchList batchList1 = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                            .eq("bar_code",dmsBatchList.getBarCode())
                            .eq("type",BatchListType.RETURN_FACTORY_STORE_WAREHOUSE.getCode())
                            .eq("circulation_batch",dmsBatchList.getBatch())
                    );
                    // 判断是否已出库 如果有接收方入库记录 则已出库电池
                    if(batchList != null && batchList.getType().equals(BatchListType.OUT_OF_STOCK.getCode())){
                        failDesc = LeaseExceEnums.OUT_OF_STOCK.getMessage();
                        result = false;
                    }
                    if(batchList1 != null && batchList1.getType()
                            .equals(BatchListType.RETURN_FACTORY_STORE_WAREHOUSE.getCode())){
                        failDesc = LeaseExceEnums.RETURN_CONFIRMATION.getMessage();
                        result = false;
                    }
                    if(result){
                        actualNumber = 0;
                        DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>()
                                .eq("bar_code",dmsBatchList.getBarCode()));
                        batch = outbatch;
                        //如果流转给运营人员 修改电池当前批次 等待领取修改电池状态
                        if(type.equals(OutStockType.OUTBOUND_OPERATION.getCode())){
                            dmsBattery.setBatch(batch);
                            dmsBatteryService.updateById(dmsBattery);
                        }else if (type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())) {
                            if(dmsDepot.getDepotType().equals(0)){
                                // 添加电池返厂log
                                // 如果已入库电池 添加电池日志log
                                Map<String,Object> map = new HashMap<>();
                                map.put("userName",userOperator.getUsername());
                                map.put("userId",userOperator.getId());
                                map.put("node",BatteryLogNode.RETURN_FACTORY.getCode());
                                map.put("depotName",dmsDepot.getDepotName());
                                map.put("depotId",dmsDepot.getId());
                                map.put("barCode",dmsBattery.getBarCode());
                                map.put("batch",dmsBatchList.getBatch());
                                batteryLogUtil.createBatteryLog(BatteryLogType.RETURN_FACTORY.getCode(),map);

                                dmsBattery.setStatus(BatteryStatus.RETURNED_FACTORY.getCode());
                                //出库返厂 需要修改电池状态为已返厂
                                dmsBattery.setBatch(batch);
                                dmsBatteryService.updateById(dmsBattery);
                            }

                        }
                        updateBatch(dmsBatchList,type,userName,userId,batch,receiving,outbatch);
                        actualNumber ++;
                        result = true;

                        DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
                        batteryLifeRecord.setUserId(userOperator.getId());
                        batteryLifeRecord.setBarCode(dmsBatchList.getBarCode());
                        batteryLifeRecord.setLifeStatus(BatteryStatus.OUT_WAREHOUSE.getCode());
                        batteryLifeRecord.setCtime(new Date());
                        batteryLifeRecordService.insert(batteryLifeRecord);
                    }
                    planNum++;
                    list.add(createScanBatteryResul(dmsBatchList.getBarCode(),result,failDesc));
                }

                //保存仓库入库数  只有总仓出库不需要确认才减仓库库存
                if(type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())
                        && userOperator.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
                    dmsDepot.setOutStock(dmsDepot.getOutStock()+actualNumber);
                    dmsDepot.setStock(dmsDepot.getStock()-actualNumber);
                    dmsDepotService.updateById(dmsDepot);
                }
            }
        }else{
            //扫码出库
//            planNum = barCodes.length;
            for(String barCode : barCodes){
                failDesc = "";
                result = true;
                Integer toPlanId = null;
                DmsReceive dmsReceive = null;
                DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("bar_code",barCode)
                        .eq("status", IsTrueEnum.TRUE.getCode())
                        .orderBy("id",false));
                DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>()
                        .eq("bar_code",barCode));
                if(Objects.nonNull(dmsBatchList)){
                    dmsReceive = dmsReceiveService.selectOne(new EntityWrapper<DmsReceive>()
                            .eq("batch",dmsBatchList.getBatch()).eq("depot_id",depotId));
                }
                if(Objects.nonNull(dmsReceive)){
                    if(toPlanId == null){
                        toPlanId = dmsReceive.getPlanId();
                    }
                }
                if(Objects.nonNull(dmsReceive) && supplierId == null && planId == null && supplierName == null && planName == null){
                    planId = dmsReceive.getPlanId();
                    planName = dmsReceive.getPlanName();
                    supplierId = dmsReceive.getSupplierId();
                    supplierName = dmsReceive.getSupplierName();
                }
                if(dmsBatchList == null){
                    failDesc = LeaseExceEnums.NO_STORAGE_RECORD.getMessage();
                    result = false;
                }else if(dmsBatchList != null && dmsBatchList.getOutStatus() != null){
                    failDesc = LeaseExceEnums.OUT_OF_STOCK.getMessage();
                    result = false;
                }else if(!dmsBattery.getDepotId().equals(userOperator.getDepotId())){
                    failDesc = LeaseExceEnums.NO_STORAGE_RECORD.getMessage();
                    result = false;
                }else if(!type.equals(OutStockType.OUTBOUND_OPERATION.getCode())
                        && planId != null && !planId.equals(toPlanId)){
                    failDesc = LeaseExceEnums.DIFFERENT_PLANS.getMessage();
                    result = false;
                }else{
                    if(result){
                        actualNumber = 0;
                        if(type.equals(OutStockType.OUTBOUND_OPERATION.getCode())){
                            batch = outbatch;
                            dmsBattery.setBatch(batch);
                            dmsBatteryService.updateById(dmsBattery);
                        }else if (type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())) {
                            if(dmsDepot.getDepotType().equals(0)){
                                // 添加电池返厂log
                                // 如果已入库电池 添加电池日志log
                                Map<String,Object> map = new HashMap<>();
                                map.put("userName",userOperator.getUsername());
                                map.put("userId",userOperator.getId());
                                map.put("node",BatteryLogNode.RETURN_FACTORY.getCode());
                                map.put("depotName",dmsDepot.getDepotName());
                                map.put("depotId",dmsDepot.getId());
                                map.put("barCode",dmsBattery.getBarCode());
                                map.put("batch",dmsBatchList.getBatch());
                                batteryLogUtil.createBatteryLog(BatteryLogType.RETURN_FACTORY.getCode(),map);

                                dmsBattery.setStatus(BatteryStatus.RETURNED_FACTORY.getCode());
                                //出库返厂 需要修改电池状态为已返厂
                                dmsBattery.setBatch(batch);
                                dmsBatteryService.updateById(dmsBattery);
                            }
                        }
                        updateBatch(dmsBatchList,type,userName,userId,batch,receiving,outbatch);
                        result = true;
                        actualNumber ++;
                        //保存仓库入库数  只有总仓出库不需要确认才减仓库库存
                        if(type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())
                                && userOperator.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
                            dmsDepot.setOutStock(dmsDepot.getOutStock()+actualNumber);
                            dmsDepot.setStock(dmsDepot.getStock()-actualNumber);
                            dmsDepotService.updateById(dmsDepot);
                        }

                        DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
                        batteryLifeRecord.setUserId(userOperator.getId());
                        batteryLifeRecord.setBarCode(dmsBatchList.getBarCode());
                        batteryLifeRecord.setLifeStatus(BatteryStatus.OUT_WAREHOUSE.getCode());
                        batteryLifeRecord.setCtime(new Date());
                        batteryLifeRecordService.insert(batteryLifeRecord);
                    }
                }
                planNum++;
                list.add(createScanBatteryResul(barCode,result,failDesc));
            }
        }
        if(actualNumber > 0){
            if(type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())){
                //添加出库记录
                DmsOutStock dmsOutStock = new DmsOutStock();
                dmsOutStock.setCtime(new Date());
                dmsOutStock.setBatch(outbatch);
                dmsOutStock.setType(type);
                dmsOutStock.setUserId(userOperator.getId());
                dmsOutStock.setUserName(userOperator.getUsername());
                dmsOutStock.setNumber(planNum);
                dmsOutStock.setCollect(userName);
                dmsOutStock.setAcceptWarehouse(userId);
                dmsOutStock.setDepotId(depotId);
                if(userOperator.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
                    dmsOutStock.setConfirmDate(new Date());
                    dmsOutStock.setStatus(OutStockStatus.CONFIRMED.getCode());
                }else {
                    dmsOutStock.setStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
//                    dmsOutStock.setNumber(0);
                }
                insert(dmsOutStock);

                //验证是否是分仓
                if(dmsDepot.getDepotType().equals(1)){
                    //添加入库记录
                    DmsReceive dmsReceive = new DmsReceive();
                    dmsReceive.setBatch(batch);
                    dmsReceive.setCtime(new Date());
                    dmsReceive.setAtualNum(0);
                    dmsReceive.setStatus(DmsRecevieStatus.TO_BO_CONFIRMED.getType());
                    dmsReceive.setType(DmsReceiveType.TOTAL_WAREHOUSING.getType());
                    dmsReceive.setUserId(userOperator.getId());
                    dmsReceive.setUserName(userOperator.getUsername());
                    dmsReceive.setDepotId(userId);
                    dmsReceive.setStockNum(0);

                    dmsReceive.setPlanNum(planNum);
                    dmsReceive.setOutBatch(outbatch);
                    dmsReceive.setPlanId(planId);
                    dmsReceive.setPlanName(planName);
                    dmsReceive.setSupplierId(supplierId);
                    dmsReceive.setSupplierName(supplierName);
                    dmsReceiveService.insert(dmsReceive);
                }

            }else if(type.equals(OutStockType.SEPARATE_WAREHOUSE.getCode())){
                DmsOutStock dmsOutStock = new DmsOutStock();
                dmsOutStock.setCtime(new Date());
                dmsOutStock.setBatch(outbatch);
                dmsOutStock.setType(type);
                dmsOutStock.setUserId(userOperator.getId());
                dmsOutStock.setUserName(userOperator.getUsername());
                dmsOutStock.setNumber(planNum);
                dmsOutStock.setCollect(userName);
                dmsOutStock.setAcceptWarehouse(userId);
                dmsOutStock.setStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
                dmsOutStock.setDepotId(depotId);
                insert(dmsOutStock);

                DmsReceive dmsReceive = new DmsReceive();
                dmsReceive.setBatch(batch);
                dmsReceive.setCtime(new Date());
                dmsReceive.setAtualNum(0);
                dmsReceive.setStatus(DmsRecevieStatus.TO_BO_CONFIRMED.getType());
                dmsReceive.setType(DmsReceiveType.SUB_WAREHOUSING.getType());
                dmsReceive.setUserId(userOperator.getId());
                dmsReceive.setUserName(userOperator.getUsername());
                dmsReceive.setDepotId(userId);
                dmsReceive.setStockNum(0);
                dmsReceive.setPlanNum(planNum);
                dmsReceive.setOutBatch(outbatch);
                dmsReceive.setPlanId(planId);
                dmsReceive.setPlanName(planName);
                dmsReceive.setSupplierId(supplierId);
                dmsReceive.setSupplierName(supplierName);
                dmsReceiveService.insert(dmsReceive);
            }else{
                DmsOutStock dmsOutStock = new DmsOutStock();
                dmsOutStock.setCtime(new Date());
                dmsOutStock.setBatch(outbatch);
                dmsOutStock.setType(type);
                dmsOutStock.setUserId(userOperator.getId());
                dmsOutStock.setUserName(userOperator.getUsername());
                dmsOutStock.setNumber(planNum);
                dmsOutStock.setCollect(userName);
                dmsOutStock.setAcceptWarehouse(userId);
                dmsOutStock.setDepotId(depotId);
//                dmsOutStock.setConfirmDate(new Date());
                dmsOutStock.setStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
                insert(dmsOutStock);
            }
        }

        return list;
    }

    @Override
    public Page<OutSockReturnDto> pageList(Pageable<OutSockDto> pageable) {
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        OutSockDto outSockDto = pageable.getQuery();
//        EntityWrapper<DmsOutStock> entityWrapper = new EntityWrapper<DmsOutStock>();
        outSockDto.setDepotId(dmsUser.getDepotId());
        List<OutSockReturnDto> outSockReturnDtos = dmsOutStockMapper.pageList(outSockDto);


        /*if(dmsUser.getDepotId() != null){
            entityWrapper.eq("depot_id",dmsUser.getDepotId());
        }
        if(outSockDto.getBatch() != null){
            entityWrapper.like("batch",outSockDto.getBatch());
        }
        if(outSockDto.getUserName() != null){
            entityWrapper.like("user_name",outSockDto.getUserName());
        }
        if(outSockDto.getQueryType() != null){
            entityWrapper.eq("type",outSockDto.getQueryType());
        }
        if(outSockDto.getStatus() != null){
            entityWrapper.eq("status",outSockDto.getStatus());
        }
        if(outSockDto.getStartTime() != null){
            entityWrapper.ge("ctime",outSockDto.getStartTime());
        }
        if(outSockDto.getEndTime() != null){
            entityWrapper.le("ctime",outSockDto.getEndTime());
        }
        entityWrapper.orderBy("ctime",false);
        List<DmsOutStock> list = selectList(entityWrapper);

        for(DmsOutStock dmsOutStock : list){
            OutSockReturnDto outSockReturnDto = new OutSockReturnDto();
            BeanUtils.copyProperties(dmsOutStock, outSockReturnDto);
            List<DmsPlanImg> imgList =  dmsPlanImgService.selectList(new EntityWrapper<DmsPlanImg>()
                    .eq("plan_id",dmsOutStock.getId())
                    .eq("is_deleted", IsTrueEnum.FALSE.getCode()).eq("type",2));
            if(imgList.size() > 0){
                outSockReturnDto.setImgList(imgList);
            }
            outSockReturnDtos.add(outSockReturnDto);
        }*/
        return PageUtil.buildPageData(pageable,outSockReturnDtos,outSockReturnDtos.size());
    }

    private ScanBatteryResultDto createScanBatteryResul(String barCode,boolean result,String failDesc){
        ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
        batteryResultDto.setBarCode(barCode);
        batteryResultDto.setResult(result);
        batteryResultDto.setFailDesc(failDesc);
        return  batteryResultDto;
    }

    private void updateBatch(DmsBatchList dmsBatchList,Integer type,String userName,Integer userId,String batch,Integer depotId,String outbatch){
        DmsBatchList batchList = new DmsBatchList();
        batchList.setBarCode(dmsBatchList.getBarCode());
        batchList.setStatus(IsTrueEnum.FALSE.getCode());
        batchList.setFirstTime(dmsBatchList.getFirstTime());
        batchList.setBatch(batch);
        batchList.setCirculationBatch(dmsBatchList.getBatch());
        batchList.setDepotId(userId);
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        dmsBatchList.setUtime(null);
        if(dmsUser.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode()) &&
                type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())){
            dmsBatchList.setOutStatus(OutStockStatus.CONFIRMED.getCode());
            dmsBatchList.setUtime(new Date());
            batchList.setType(BatchListType.RETURN_FACTORY_STORE_WAREHOUSE.getCode());
        }else if(dmsUser.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode()) &&
                type.equals(OutStockType.SEPARATE_WAREHOUSE.getCode())){
            dmsBatchList.setOutStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
            batchList.setType(BatchListType.WAREHOUSING.getCode());
        }else if(type.equals(OutStockType.OUTBOUND_OPERATION.getCode())){
            batchList.setType(BatchListType.WAREHOUSING.getCode());
            dmsBatchList.setOutStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
            dmsBatchList.setUtime(null);
        }else if(type.equals(OutStockType.RETURN_FROM_STORAGE.getCode())
                && dmsUser.getTerminal().equals(TerminalEnums.WEB.getCode())){
            batchList.setType(BatchListType.WAREHOUSING.getCode());
            dmsBatchList.setOutStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
        }else {
            dmsBatchList.setUtime(null);
            batchList.setType(BatchListType.OUT_OF_STOCK.getCode());
            dmsBatchList.setOutStatus(OutStockStatus.TO_BE_CONFIRMED.getCode());
        }

        dmsBatchList.setOutType(type);
        dmsBatchList.setReceiver(userName);
        dmsBatchList.setReceiverId(userId);
        dmsBatchListService.updateById(dmsBatchList);
        //创建一条出库记录
        dmsBatchList.setType(BatchListType.OUT_OF_STOCK.getCode());
        dmsBatchList.setId(null);
        dmsBatchList.setCirculationBatch(dmsBatchList.getBatch());
        dmsBatchList.setBatch(outbatch);
        dmsBatchListService.insert(dmsBatchList);
        //创建一条入库记录
        dmsBatchListService.insert(batchList);
    }
}
