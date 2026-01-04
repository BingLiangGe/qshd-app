package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.dms.dao.DmsReturnMapper;
import com.gizwits.lease.dms.device.dto.ReturnDto;
import com.gizwits.lease.dms.device.dto.ReturnQueryDto;
import com.gizwits.lease.dms.device.dto.ScanBatteryResultDto;
import com.gizwits.lease.dms.device.entity.*;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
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
 * 退货管理 业务实现类
 */
@Service
public class DmsReturnServiceImpl extends ServiceImpl<DmsReturnMapper,DmsReturn> implements IDmsReturnService {

    @Autowired
    private DmsReturnMapper dmsReturnMapper;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private IDmsBatchListService dmsBatchListService;

    @Autowired
    private IDmsPlanImgService dmsPlanImgService;

    @Autowired
    private IDmsSupplierService dmsSupplierService;

    @Autowired
    private IDmsDepotService dmsDepotService;
    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Override
    public List<ScanBatteryResultDto> createReturns(ReturnDto returnDto) {
        DmsUser userOperator = dmsUserService.getCurrentUser();
        boolean result ;
        List<ScanBatteryResultDto> list = new ArrayList<>();
        Integer depotId = userOperator.getDepotId();
        Integer number = 0;

        String bat = DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
        Integer num = redisService.getDmsBatch(bat+depotId) == null ? 0:redisService.getDmsBatch(bat+depotId);
        String key = bat+depotId.toString();
        redisService.cacheDmsBatch(key,num+1);
        String batch = bat + NumberUtil.threeNumber(num);

        for(String barCode : returnDto.getBraCodes()){
            result = true;
            String failDesc="";
            DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>()
                    .eq("bar_code",barCode));
            if(returnDto.getType().equals(1)){
                DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("bar_code",barCode)
                        .eq("type",BatchListType.RETURN.getCode()));
                if(Objects.nonNull(batchList) && batchList.getStatus().equals(IsTrueEnum.TRUE.getCode())){
                    failDesc = LeaseExceEnums.RETURNS.getMessage();
                    result = false;
                }else if(Objects.nonNull(batchList) && batchList.getStatus().equals(IsTrueEnum.FALSE.getCode())){
                    failDesc = LeaseExceEnums.RETURNED_GOODS.getMessage();
                    result = false;
                }

                OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("bar_sn",barCode));
                if(orderBase != null && orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())){
                    failDesc = LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP.getMessage();
                    result = false;
                }
            }else{
                // 验证电池是否为空
                if(Objects.isNull(dmsBattery)){
                    failDesc = LeaseExceEnums.BATTERY_FREE_RECORDING.getMessage();
                    result = false;
                }else {
                    // 判断当前电池是否是该供应商提供的
                    if(!dmsBattery.getSupplierId().equals(returnDto.getSupplierId())){
                        failDesc = LeaseExceEnums.BATTERY_SUPPLIER_MISMATCH.getMessage();
                        result = false;
                    }
                    // 验证是否已退货或者已回收
                    if(dmsBattery.getStatus().equals(BatteryStatus.RETURN_GOODS.getCode())
                            || dmsBattery.getStatus().equals(BatteryStatus.RECOVERY.getCode())){
                        failDesc = LeaseExceEnums.RETURNS.getMessage();
                        result = false;
                    }
                }
            }

            if(result){
                DmsBatchList dmsBatchList = new DmsBatchList();
                dmsBatchList.setBarCode(barCode);
                if(returnDto.getType().equals(1)){
                    dmsBatchList.setType(BatchListType.RETURN.getCode());
                }else {
                    dmsBatchList.setType(BatchListType.RECOVERY.getCode());
                }

                if(dmsBattery != null){
                    dmsBatchList.setFirstTime(dmsBattery.getInitialTime());
                }
                dmsBatchList.setStatus(IsTrueEnum.FALSE.getCode());
                dmsBatchList.setBatch(batch);
                dmsBatchList.setDepotId(userOperator.getDepotId());
                dmsBatchListService.insert(dmsBatchList);
                number++;
            }

            ScanBatteryResultDto scanBatteryResultDto = new ScanBatteryResultDto();
            scanBatteryResultDto.setBarCode(barCode);
            scanBatteryResultDto.setFailDesc(failDesc);
            scanBatteryResultDto.setResult(result);
            list.add(scanBatteryResultDto);
        }
        if(number > 0){
            DmsReturn dmsReturn = new DmsReturn();
            dmsReturn.setBatch(batch);
            dmsReturn.setCtime(new Date());
            dmsReturn.setNumber(number);
            dmsReturn.setStatus(ReturnStatus.TO_BE_CONFIRMED.getCode());
            dmsReturn.setUserId(userOperator.getId());
            dmsReturn.setUserName(userOperator.getUsername());
            dmsReturn.setDepotId(userOperator.getDepotId());
            dmsReturn.setType(returnDto.getType());
            if(Objects.nonNull(returnDto.getSupplierId())){
                dmsReturn.setSupplierId(returnDto.getSupplierId());
                DmsSupplier dmsSupplier = dmsSupplierService.selectById(returnDto.getSupplierId());
                dmsReturn.setSupplierName(dmsSupplier.getAbbreviation());
            }
            insert(dmsReturn);
        }
        return list;
    }

    @Override
    public Page<ReturnDto> pageList(Pageable<ReturnQueryDto> pageable) {
        ReturnQueryDto returnQueryDto = pageable.getQuery();
        DmsUser userOperator = dmsUserService.getCurrentUser();
        EntityWrapper<DmsReturn> entityWrapper = new EntityWrapper<DmsReturn>();

        if(userOperator.getTerminal() != 10){
            entityWrapper.eq("depot_id",userOperator.getDepotId());
        }
        if(returnQueryDto.getBatch() != null){
            entityWrapper.like("batch",returnQueryDto.getBatch());
        }
        if(returnQueryDto.getUserName() != null){
            entityWrapper.like("user_name",returnQueryDto.getUserName());
        }
        if(returnQueryDto.getType() != null){
            entityWrapper.eq("type",returnQueryDto.getType());
        }
        if(returnQueryDto.getStatus() != null){
            entityWrapper.eq("status",returnQueryDto.getStatus());
        }
        if(returnQueryDto.getStartTime() != null){
            entityWrapper.ge("ctime",returnQueryDto.getStartTime());
        }
        if(returnQueryDto.getEndTime() != null){
            entityWrapper.le("ctime",returnQueryDto.getEndTime());
        }
        entityWrapper.orderBy("ctime",false);
        List<DmsReturn> list = dmsReturnMapper.selectList(entityWrapper);
        List<ReturnDto> receiveReturnDtos = new ArrayList<>();
        for(DmsReturn dmsReturn : list){
            ReturnDto returnDto = new ReturnDto();
            BeanUtils.copyProperties(dmsReturn, returnDto);
            List<DmsPlanImg> imgList =  dmsPlanImgService.selectList(new EntityWrapper<DmsPlanImg>()
                    .eq("plan_id",dmsReturn.getId())
                    .eq("is_deleted", IsTrueEnum.FALSE.getCode())
                    .eq("type",3));
            if(imgList.size() > 0){
                returnDto.setImgList(imgList);
            }
            receiveReturnDtos.add(returnDto);
        }

        return PageUtil.buildPageData(pageable,receiveReturnDtos,receiveReturnDtos.size());
    }

    @Override
    public boolean confirmReturn(ReturnDto returnDto) {
        boolean falg = false;
        DmsReturn dmsReturn = dmsReturnMapper.selectById(returnDto.getId());
        List<DmsBatchList> lists = dmsBatchListService.selectList(new EntityWrapper<DmsBatchList>()
                .eq("batch",dmsReturn.getBatch()));
        DmsUser dmsUser = dmsUserService.getCurrentUser();

        DmsDepot dmsDepot = dmsDepotService.selectById(dmsUser.getDepotId());

        for(DmsBatchList dmsBatchList : lists){
            dmsBatchList.setStatus(IsTrueEnum.TRUE.getCode());
            falg = dmsBatchListService.updateById(dmsBatchList);
            DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",dmsBatchList.getBarCode()));
            if(Objects.nonNull(dmsBattery)){
                dmsBattery.setIsDeleted(IsTrueEnum.TRUE.getCode());
                if(dmsBatchList.getType().equals(BatchListType.RETURN.getCode())){
                    dmsBattery.setStatus(BatteryStatus.RETURN_GOODS.getCode());
                    // 退货
                    // 如果已入库电池 添加电池日志log
                    Map<String,Object> map = new HashMap<>();
                    map.put("userName",dmsUser.getUsername());
                    map.put("userId",dmsUser.getId());
                    map.put("node",BatteryLogNode.RETURN_GOODS.getCode());
                    map.put("depotName",dmsDepot.getDepotName());
                    map.put("depotId",dmsDepot.getId());
                    map.put("barCode",dmsBattery.getBarCode());
                    map.put("batch",returnDto.getBatch());
                    batteryLogUtil.createBatteryLog(BatteryLogType.RETURN_GOODS.getCode(),map);
                }else {
                    dmsBattery.setStatus(BatteryStatus.RECOVERY.getCode());
                    // 回收 添加电池log
                    Map<String,Object> map = new HashMap<>();
                    map.put("userName",dmsUser.getUsername());
                    map.put("userId",dmsUser.getId());
                    map.put("node",BatteryLogNode.RECLAIM.getCode());
                    map.put("depotName",dmsDepot.getDepotName());
                    map.put("depotId",dmsDepot.getId());
                    map.put("barCode",dmsBattery.getBarCode());
                    map.put("batch",returnDto.getBatch());
                    map.put("supplierName",returnDto.getSupplierName());
                    batteryLogUtil.createBatteryLog(BatteryLogType.RECLAIM.getCode(),map);
                }
                dmsBatteryService.updateById(dmsBattery);
            }
        }
        if(falg){
            dmsReturn.setStatus(ReturnStatus.confirmed.getCode());
            dmsReturnMapper.updateById(dmsReturn);
        }
        return falg;
    }
}
