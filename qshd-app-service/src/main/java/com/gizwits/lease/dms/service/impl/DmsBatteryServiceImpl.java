package com.gizwits.lease.dms.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.device.battery.dto.BatteryUpdateDto;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dao.DmsBatteryMapper;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.*;
import com.gizwits.lease.dms.dto.BatteryListDto;
import com.gizwits.lease.dms.dto.BatteryPositionDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.dms.dto.IndexDataQueryDto;
import com.gizwits.lease.dms.enums.BatterySourceEnums;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.dto.OrderBaseOccupyDto;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.JxlExcelUtils;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * dms电池设备表 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
@Service
public class DmsBatteryServiceImpl extends ServiceImpl<DmsBatteryMapper, DmsBattery> implements IDmsBatteryService {

    Logger logger = LoggerFactory.getLogger(DmsBatteryServiceImpl.class);

    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private IDmsBatteryLifeRecordService batteryLifeRecordService;

    @Autowired
    DmsBatteryMapper batteryDao;

    @Autowired
    DeviceService cabinetDeviceService;

    @Autowired
    IDmsCabinetReportExcpService cabinetReportExcpService;

    @Autowired
    IDmsUserBindCabinetService userBindCabinetService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private IDmsPlanService dmsPlanService;

    @Autowired
    private IDmsDepotService dmsDepotService;

    @Autowired
    private IDmsReceiveService dmsReceiveService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private IDmsBatchListService dmsBatchListService;

    @Autowired
    private IDmsOutStockService dmsOutStockService;

    @Autowired
    private BatteryLogUtil batteryLogUtil;

    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    private IDmsSupplierService dmsSupplierService;

    @Override
    public void setDeviceExtCabinetDoorService(DeviceExtCabinetDoorService deviceExtCabinetDoorService) {
        this.deviceExtCabinetDoorService = deviceExtCabinetDoorService;
    }

    @Override
    public DmsBattery getBatteryBySno(String sno) {
        EntityWrapper<DmsBattery> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", sno)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        DmsBattery deviceBattery = selectOne(entityWrapper);
        return deviceBattery;
    }
    /**
     * @Author fuzball
     * @Description 通过电池条码查询dms电池信息
     * @Date 2019/12/5 16:07
     * @Param
     * @return
     **/
    @Override
    public DmsBattery getBatteryByBarcode(String barCode) {
        EntityWrapper<DmsBattery> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("bar_code", barCode)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        DmsBattery deviceBattery = selectOne(entityWrapper);
        return deviceBattery;
    }
    /**
     * @Author fuzball
     * @Description 通过机智云主动上报查询电池缓存信息
     * @Date 2019/12/5 16:11
     * @Param
     * @return
     **/
    @Override
    public JSONObject getBatteryInfoByGiz(String batteryMac) {
        String productKey = "7245c275e5f445d8beb4d51175828561";
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(productKey, batteryMac);
        if (jsonObject == null || jsonObject.toJSONString().equals("{}")) {
            logger.error("not find in redis cache:" + batteryMac);
            return null;
        }
        try {
            String barCode = jsonObject.getString("sn");
            byte[] bytes = Hex.decodeHex(barCode.toCharArray());
            barCode = new String(bytes).trim();
            jsonObject.put("sn",barCode);
        } catch (Exception e) {
            logger.error("电池条码解析错误={}", e);
        }
        return jsonObject;
    }

    @Override
    public boolean getBat(DeviceDto deviceDto) {
        /*if(deviceDto.getBarCode()!= null){
            //电池条码
            String barcode = deviceDto.getBarCode();
            //替换条码中KD为0Y
            deviceDto.setBarCode(barcode.replaceFirst("KD","0Y"));
        }*/
        DmsBattery dmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",deviceDto.getBarCode()));
        if(dmsBattery == null){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERIES_DO_NOT_EXIS);
        }
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        if (dmsUser.getId().equals(dmsBattery.getUserId())){
            if (BatteryStatus.OPERATOR.getCode().equals(dmsBattery.getStatus())){
                LeaseException.throwSystemException(LeaseExceEnums.ALREADY_OWNED);
            }
        }
        if (dmsBattery.getStatus().equals(BatteryStatus.SERVICE_ORDER.getCode())){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERY_ON_USING_ORDER);
        }
        //修改分仓出库状态为已领用
        DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                .eq("bar_code",deviceDto.getBarCode())
                .eq("out_type",OutStockType.OUTBOUND_OPERATION.getCode())
                .eq("out_status",OutStockStatus.TO_BE_CONFIRMED.getCode()));
        if(Objects.isNull(dmsBatchList)){
            LeaseException.throwSystemException(LeaseExceEnums.NO_DEPOT_OPERATION);
        }
        dmsBatchList.setOutStatus(OutStockStatus.CONFIRMED.getCode());
        dmsBatchList.setUtime(new Date());

        String batch = dmsBatchList.getBatch();

        DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                .eq("bar_code",deviceDto.getBarCode())
                .eq("circulation_batch",batch)
                .eq("depot_id",dmsUser.getId())
                .eq("type",BatchListType.WAREHOUSING.getCode()));
        if(Objects.isNull(batchList)){
            LeaseException.throwSystemException(LeaseExceEnums.THE_BATTERY_COLLECTOR_IS_NOT_YOU);
        }
        DmsBatchList batchList1 = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                .eq("bar_code",deviceDto.getBarCode())
                .eq("circulation_batch",batchList.getCirculationBatch())
                .eq("type",BatchListType.OUT_OF_STOCK.getCode())
                .eq("receiver_id",dmsUser.getId())
                .eq("out_status",OutStockStatus.TO_BE_CONFIRMED.getCode()));
        batchList1.setOutStatus(OutStockStatus.CONFIRMED.getCode());
        batchList1.setUtime(new Date());
        dmsBatchListService.updateById(batchList1);

        batch = batchList.getBatch();
        DmsOutStock dmsOutStock = dmsOutStockService.selectOne(new EntityWrapper<DmsOutStock>()
                .eq("batch",batch).eq("depot_id",batchList1.getDepotId())
                .eq("status",OutStockStatus.TO_BE_CONFIRMED.getCode()));
        if(Objects.nonNull(dmsOutStock)){
            dmsOutStock.setStatus(OutStockStatus.CONFIRMED.getCode());
            dmsOutStock.setConfirmDate(new Date());
            dmsOutStockService.updateById(dmsOutStock);
        }

        dmsBatchListService.updateById(dmsBatchList);
        //修改仓库库存
        Integer depotId = dmsBatchList.getDepotId();
        DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
        dmsDepot.setOutStock(dmsDepot.getOutStock()+1);
        dmsDepot.setStock(dmsDepot.getStock()-1);
        dmsDepotService.updateById(dmsDepot);

        DmsBattery batteryForUpdate = new DmsBattery();
        batteryForUpdate.setSno(dmsBattery.getSno());
        batteryForUpdate.setUserId(dmsUser.getId());
        batteryForUpdate.setStatus(BatteryStatus.OPERATOR.getCode());
        batteryForUpdate.setUtime(new Date());
        batteryForUpdate.setRemark(BatteryStatus.OPERATOR.getDesc());
        batteryForUpdate.setDepotId(dmsUser.getId());
        updateById(batteryForUpdate);

        // 添加DB领用电池记录
        DmsUser user = dmsUserService.getCurrentUser();
        Map<String,Object> map = new HashMap<>();
        map.put("userName",user.getUsername());
        map.put("userId",user.getId());
        map.put("node",BatteryLogNode.DB_COLLAR_USE.getCode());
        map.put("barCode",dmsBattery.getBarCode());
        map.put("batch",batch);
        batteryLogUtil.createBatteryLog(BatteryLogType.DB_COLLAR_USE.getCode(),map);

        // TODO 添加领取记录
        DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
        batteryLifeRecord.setLifeStatus(BatteryStatus.OPERATOR.getCode());
        batteryLifeRecord.setBarCode(dmsBattery.getBarCode());
        batteryLifeRecord.setUserId(dmsUser.getId());
        batteryLifeRecord.setCtime(new Date());
        return  batteryLifeRecordService.insert(batteryLifeRecord);
    }

    @Override
    public List<ScanBatteryResultDto> batteryInOrOutWareHouse(ScanBatteryDto batteryDto) {
        List<ScanBatteryResultDto> list = new ArrayList<>();
        String[] barcodes  = batteryDto.getBraCodes();
        DmsUser userOperator = dmsUserService.getCurrentUser();
        Integer dmsPlanId = batteryDto.getPlanId();
        //从reids里获取当前次数
        Integer depotId =  userOperator.getDepotId();
        String bat = "T"+DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
        Integer num = redisService.getDmsBatch(bat+depotId);
        redisService.cacheDmsBatch(bat+depotId,num+1);
        String batch = NumberUtil.threeNumber(num);

        for(String barcode : barcodes){
            String updateBracode = barcode;

            boolean result = false;
            String failDesc="";
            if(StringUtils.isEmpty(barcode)){
                result =false;
                failDesc=LeaseExceEnums.EMPTY_CODE.getMessage();
                ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
                batteryResultDto.setBarCode(updateBracode);
                batteryResultDto.setResult(result);
                batteryResultDto.setFailDesc(failDesc);
                list.add(batteryResultDto);
                continue;
            }

            if (barcode.length()<15 || barcode.length()>30 || !barcode.matches("((\\d)|([a-z])|([A-Z]))+")){
                result =false;
                failDesc="条码不符合规范";
                ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
                batteryResultDto.setBarCode(updateBracode);
                batteryResultDto.setResult(result);
                batteryResultDto.setFailDesc(failDesc);
                list.add(batteryResultDto);
                continue;
            }


            if (Objects.isNull(userOperator)){
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barcode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            DmsBattery dmsBattery = selectOne(wrapper);
            //入库
            if (batteryDto.getCtrlType().equals(ScanBatteryDto.INWAREHOUSE_CTRLTYPE)){
                Date nowDate = new Date();
                if (Objects.nonNull(dmsBattery)){
                    if(dmsBattery.getUserId() == null || !dmsBattery.getUserId().equals(userOperator.getId())
                            || !dmsBattery.getStatus().equals(BatteryStatus.IN_WAREHOUSE.getCode())){
                        if(dmsBattery.getUserId() != null && !dmsBattery.getUserId().equals(userOperator.getId())){
                            failDesc = LeaseExceEnums.SUCCESSFUL_CIRCULATION.getMessage();
                        }else{
                            failDesc = LeaseExceEnums.WAREHOUSING_SUCCESS_TOO.getMessage();
                        }
                        dmsBattery.setUserId(userOperator.getId());
                        dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                        dmsBattery.setCity(userOperator.getCity());
                        dmsBattery.setProvince(userOperator.getProvince());
                        dmsBattery.setUtime(nowDate);
                        result = updateById(dmsBattery);

                    }else{
                        result =false;
                        failDesc=LeaseExceEnums.REPEATE_IN_WAREHOUSE.getMessage();
                        ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
                        batteryResultDto.setBarCode(updateBracode);
                        batteryResultDto.setResult(result);
                        batteryResultDto.setFailDesc(failDesc);
                        list.add(batteryResultDto);
                        continue;
                    }
                }else{
                    dmsBattery = createDmsBattery(userOperator,barcode,false,null,null);
                    result = true;
                    failDesc = LeaseExceEnums.SUCCESSFUL_CIRCULATION.getMessage();


                }
                if (result){
                    createDmsBatteryLifeRecord(userOperator,barcode,BatteryStatus.IN_WAREHOUSE.getCode());
                }
                // 出库
            }else if (batteryDto.getCtrlType().equals(ScanBatteryDto.OUTWAREHOUSE_CTRLTYPE)){
                dmsBattery.setStatus(BatteryStatus.OUT_WAREHOUSE.getCode());
                dmsBattery.setUserId(userOperator.getId());
                dmsBattery.setProvince(userOperator.getProvince());
                dmsBattery.setCity(userOperator.getCity());
                dmsBattery.setOutTime(new Date());
                dmsBattery.setUtime(new Date());
                result = updateById(dmsBattery);
                failDesc = LeaseExceEnums.SUCCESSFUL_EXPORT.getMessage();
                if (result){
                    createDmsBatteryLifeRecord(userOperator,barcode,BatteryStatus.OUT_WAREHOUSE.getCode());
                }
                //返厂
            }else if(batteryDto.getCtrlType().equals(ScanBatteryDto.RETURNTOFACTORY_CTRLTYPE)){
                if(Objects.isNull (dmsBattery)){
                    result =false;
                    failDesc=LeaseExceEnums.BATTERY_NOT_FOUND.getMessage();
                    ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
                    batteryResultDto.setBarCode(updateBracode);
                    batteryResultDto.setResult(result);
                    batteryResultDto.setFailDesc(failDesc);
                    list.add(batteryResultDto);
                    continue;
                }else if (
                        dmsBattery.getStatus().equals(BatteryStatus.IN_WAREHOUSE.getCode())||
                                dmsBattery.getStatus().equals(BatteryStatus.OUT_WAREHOUSE.getCode())||
                                dmsBattery.getStatus().equals(BatteryStatus.SERVICE_CABINET.getCode())||
                                dmsBattery.getStatus().equals(BatteryStatus.SERVICE_ORDER.getCode())||
                                dmsBattery.getStatus().equals(BatteryStatus.SERVICE_ORDER_END.getCode())||
                                dmsBattery.getStatus().equals(BatteryStatus.OPERATOR.getCode())
                ){
                    dmsBattery.setStatus(BatteryStatus.RETURNED_FACTORY.getCode());
                    dmsBattery.setUserId(userOperator.getId());
                    dmsBattery.setProvince(userOperator.getProvince());
                    dmsBattery.setCity(userOperator.getCity());
                    dmsBattery.setUtime(new Date());
                    result = updateById(dmsBattery);
                    failDesc = LeaseExceEnums.RETURN_TO_FACTORY_SUCCESS.getMessage();
                    if (result){
                        createDmsBatteryLifeRecord(userOperator,barcode,BatteryStatus.RETURNED_FACTORY.getCode());
                    }
                }else{
                    result =false;
                    failDesc=LeaseExceEnums.STATE_NOT_ALLOWED.getMessage();
                    ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
                    batteryResultDto.setBarCode(updateBracode);
                    batteryResultDto.setResult(result);
                    batteryResultDto.setFailDesc(failDesc);
                    list.add(batteryResultDto);
                    continue;
                }
                //首次入库
            }else if(batteryDto.getCtrlType().equals(ScanBatteryDto.FIRST_WAREHOUSING)){

                if(!userOperator.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
                    failDesc = LeaseExceEnums.UNAUTHORIZED_OPERATION.getMessage();
                }else if(dmsBattery != null && !dmsBattery.getStatus().equals(BatteryStatus.UNKNOW.getCode())){
                    failDesc = LeaseExceEnums.WAREHOUSING.getMessage();
                }else{
                    if(dmsBattery == null ){
                        //为空增加
                        DmsPlan dmsPlan = dmsPlanService.selectById(dmsPlanId);
                        dmsBattery = createDmsBattery(userOperator,barcode,true,batch,dmsPlan);

                        //首次入库添加电池log记录
                        DmsUser user = dmsUserService.getCurrentUser();
                        Map<String,Object> map = new HashMap<>();
                        map.put("userName",user.getUsername());
                        map.put("userId",user.getId());
                        map.put("node",BatteryLogNode.MAIN_WAREHOUSE.getCode());
                        map.put("depotId",depotId);
                        DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
                        map.put("depotName",dmsDepot);
                        map.put("barCode",dmsBattery.getBarCode());
                        batteryLogUtil.createBatteryLog(BatteryLogType.FIRST_WAREHOUSING.getCode(),map);

                        result = true;
                    }else if(dmsBattery.getStatus().equals(BatteryStatus.UNKNOW.getCode())){
                        //未知修改
                        dmsBattery.setUserId(userOperator.getId());
                        dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                        dmsBattery.setCity(userOperator.getCity());
                        dmsBattery.setProvince(userOperator.getProvince());
                        dmsBattery.setUtime(new Date());
                        dmsBattery.setInitialTime(new Date());
                        dmsBattery.setBatch(batch);
                        dmsBattery.setDepotId(depotId);
                        result = updateById(dmsBattery);
                    }
                    if(result){
                        createDmsBatteryLifeRecord(userOperator,barcode,BatteryStatus.IN_WAREHOUSE.getCode());
                    }
                }
            }
            ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
            batteryResultDto.setBarCode(updateBracode);
            batteryResultDto.setResult(result);
            batteryResultDto.setFailDesc(failDesc);
            list.add(batteryResultDto);
        }



        return  list;
    }

    public DmsBattery createDmsBattery(DmsUser dmsUser,String barcode,Boolean falg,String batch,DmsPlan dmsPlan){
        Date nowDate = new Date();
        DmsBattery dmsBattery = new DmsBattery();
        dmsBattery.setSno(generatetBatteryDeviceSno());
        dmsBattery.setCtime(nowDate);
        dmsBattery.setUserId(dmsUser.getId());
        dmsBattery.setBarCode(barcode);
        dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
        dmsBattery.setCity(dmsUser.getCity());
        dmsBattery.setProvince(dmsUser.getProvince());
        dmsBattery.setUtime(nowDate);
        dmsBattery.setEntryTime(nowDate);
        dmsBattery.setDepotId(dmsUser.getDepotId());
        dmsBattery.setBatch(batch);
        dmsBattery.setSupplierId(dmsPlan.getSupplierId());
        dmsBattery.setSupplierName(dmsPlan.getSupplierName());
        DmsDepot dmsDepot = dmsDepotService.selectById(dmsUser.getDepotId());

        //是否首次入库
        if(falg){
            dmsBattery.setSource(BatterySourceEnums.FACTORY_ENTRY.getCode());
            dmsBattery.setInitialTime(new Date());
            dmsBattery.setSupplierId(dmsPlan.getSupplierId());
            dmsBattery.setInitiBatch(batch);
            dmsBattery.setLife(dmsPlan.getLife());
            if(dmsDepot.getAttributionType().equals(1)){
                dmsBattery.setLeaseholderId(dmsDepot.getAscriptionId());
                dmsBattery.setLeaseholderName(dmsDepot.getDepotAscription());
            }else {
                dmsBattery.setOperatorId(dmsDepot.getAscriptionId());
                dmsBattery.setOperatorName(dmsDepot.getDepotAscription());
            }
        }else{
            dmsBattery.setSource(BatterySourceEnums.WEB_TERMINAL_ENTRY.getCode());
        }
        insert(dmsBattery);

        return dmsBattery;
    }

    public void createDmsBatteryLifeRecord(DmsUser dmsUser,String barcode,Integer code){
        DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
        batteryLifeRecord.setUserId(dmsUser.getId());
        batteryLifeRecord.setBarCode(barcode);
        batteryLifeRecord.setLifeStatus(code);
        batteryLifeRecord.setCtime(new Date());
        batteryLifeRecordService.insert(batteryLifeRecord);
    }

    @Override
    public Page<BatteryListDto> page(Pageable<BatteryForQueryDto> pageable) {
        BatteryForQueryDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        queryDto.setPageSize(pageable.getSize());

        if (Objects.nonNull(queryDto.getStatus()) &&queryDto.getStatus().size()>0){
            if (BatteryStatus.SUSPICIOUS.getCode().equals(queryDto.getStatus().get(0))){
                queryDto.getStatus().clear();
                queryDto.getStatus().add(BatteryStatus.SERVICE_CABINET.getCode());
                queryDto.getStatus().add(BatteryStatus.SERVICE_ORDER.getCode());
                queryDto.getStatus().add(BatteryStatus.SERVICE_ORDER_END.getCode());
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(new Date());
                calendar.add(Calendar.DATE, -4);
                queryDto.setUpdateTime(calendar.getTime());
            }
        }

        List<BatteryListDto> batteryListDtos = batteryDao.getPageList(queryDto);
        for (BatteryListDto batteryListDto :batteryListDtos){
            batteryListDto.setStatusDesc(BatteryStatus.batteryStatusDescription(batteryListDto.getStatus()));
            //在放入柜子的时候就去修改当前电池的拥有人
            if (BatteryStatus.SERVICE_CABINET.getCode().equals(batteryListDto.getStatus())||BatteryStatus.SERVICE_ORDER.getCode().equals(batteryListDto.getStatus())||BatteryStatus.SERVICE_ORDER_END.getCode().equals(batteryListDto.getStatus())){
                DmsUserBindCabinet bindCabinet = userBindCabinetService.getUserBindCabinetRecordByCabinetMac(batteryListDto.getCabinetMac());
                if (Objects.isNull(bindCabinet)){
                    batteryListDto.setUserName("--");
                }else{
                    if (StringUtils.isEmpty(bindCabinet.getUserName())){
                        batteryListDto.setUserName("--");
                    }else{
                        batteryListDto.setUserName(bindCabinet.getUserName());
                    }
                }
            }

            if (BatteryStatus.SERVICE_ORDER.getCode().equals(batteryListDto.getStatus())||BatteryStatus.SERVICE_ORDER_END.getCode().equals(batteryListDto.getStatus())){
                batteryListDto.setRemarkInfo("订单:"+batteryListDto.getOrderNo());
            }else if (BatteryStatus.SERVICE_CABINET.getCode().equals(batteryListDto.getStatus())){
                Device cabinetDevice = cabinetDeviceService.getDeviceByMac(batteryListDto.getCabinetMac());
                String cabinetName="";
                Integer cabinetDoor=-1;
                if (Objects.nonNull(cabinetDevice)){
                    cabinetName = cabinetDevice.getName();
                }
                if (Objects.nonNull(batteryListDto)){
                    cabinetDoor = batteryListDto.getCabinetDoor();
                }
                batteryListDto.setRemarkInfo("站点:"+cabinetName+";仓门:"+cabinetDoor);
            }else{
                batteryListDto.setRemarkInfo("--");
            }

        }
        Page<BatteryListDto> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setRecords(batteryListDtos);
        page.setTotal(batteryDao.getPageListSize(queryDto));

        return page;
    }

    @Override
    public Page<DmsBattery> myBattery(Pageable<BatteryForQueryDto> pageable) {
        BatteryForQueryDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        queryDto.setPageSize(pageable.getSize());
        EntityWrapper<DmsBattery> entityWrapper = new EntityWrapper();
        entityWrapper.eq("user_id",queryDto.getUserId());
        if(Objects.isNull(queryDto.getBatteryStatus())){
            String status = BatteryStatus.RETURN_FACTORY.getCode().toString()+"," + BatteryStatus.OPERATOR.getCode().toString();
            entityWrapper.in("status",status);
        }else if(queryDto.getBatteryStatus().equals(BatteryStatus.OPERATOR.getCode())
                || queryDto.getBatteryStatus().equals(BatteryStatus.RETURN_FACTORY.getCode())){
            entityWrapper.eq("status",queryDto.getBatteryStatus());
        }
        entityWrapper.orderBy("utime",false);

        List<DmsBattery> list = batteryDao.selectPage(pageable, entityWrapper);

        Page<DmsBattery> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setRecords(list);
        page.setTotal(batteryDao.selectCount(entityWrapper));
        return page;
    }

    @Override
    public boolean updateBatteryStatus(CabinetReportBatDto cabinetReportBatDto) {
        logger.info("updateBatteryStatus="+cabinetReportBatDto.toString());
        boolean flag =false;
        String cabinetMac = cabinetReportBatDto.getCabinetMac();
        cabinetMac = cabinetMac.toLowerCase();
        Device cabinetDevice = cabinetDeviceService.getCabinetDeviceByMac(cabinetMac);
        if (Objects.isNull(cabinetDevice)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        List<BatteryUpdateDto> batteryUpdateDtoList= cabinetReportBatDto.getBatteryUpdateDtoList();
        for (BatteryUpdateDto batteryUpdateDto:batteryUpdateDtoList) {

            if (Objects.isNull(batteryUpdateDto.getBarCode())
                    ||"null".equals(batteryUpdateDto.getBarCode())
                    ||"--".equals(batteryUpdateDto.getBarCode())
                    ||"---".equals(batteryUpdateDto.getBarCode())){
                if (Objects.isNull(batteryUpdateDto.getCabinetIndex())){
                    continue;
                }
                DmsCabinetReportExcp cabinetReportExcp= cabinetReportExcpService.getCurrentDayReoprtNullBarCode(cabinetMac,batteryUpdateDto.getCabinetIndex());
                if (Objects.isNull(cabinetReportExcp)){
                    cabinetReportExcp = new DmsCabinetReportExcp();
                    cabinetReportExcp.setBarCode("--");
                    cabinetReportExcp.setCabinetMac(cabinetMac);
                    cabinetReportExcp.setCabinetName(cabinetDevice.getName());
                    cabinetReportExcp.setCabinetProvince(cabinetDevice.getProvince());
                    cabinetReportExcp.setCabinetCity(cabinetDevice.getCity());
                    cabinetReportExcp.setCabinetDoor(batteryUpdateDto.getCabinetIndex());
                    cabinetReportExcp.setStatus(CabinetReportExcpStatus.EXCEPTION.getCode());
                    Date nowDate = new Date();
                    cabinetReportExcp.setCtime(nowDate);
                    cabinetReportExcp.setUtime(nowDate);
                    cabinetReportExcpService.insert(cabinetReportExcp);
                }else{

                    DmsCabinetReportExcp  updateCabinetReportExcp = new DmsCabinetReportExcp();
                    updateCabinetReportExcp.setId(cabinetReportExcp.getId());
                    updateCabinetReportExcp.setStatus(CabinetReportExcpStatus.EXCEPTION.getCode());
                    updateCabinetReportExcp.setBarCode("--");
                    updateCabinetReportExcp.setUtime(new Date());
                    cabinetReportExcpService.updateById(updateCabinetReportExcp);
                }
                continue;
            }
            if (Objects.nonNull(batteryUpdateDto.getBarCode())){
                DmsCabinetReportExcp cabinetReportExcp= cabinetReportExcpService.getCurrentDayReoprtNullBarCode(cabinetMac,batteryUpdateDto.getCabinetIndex());
                if (Objects.nonNull(cabinetReportExcp)){
                    if ( cabinetReportExcp.getUtime().before(new Date())){
                        DmsCabinetReportExcp  updateCabinetReportExcp = new DmsCabinetReportExcp();
                        updateCabinetReportExcp.setStatus(CabinetReportExcpStatus.NORMAL.getCode());
                        updateCabinetReportExcp.setBarCode(batteryUpdateDto.getBarCode());
                        updateCabinetReportExcp.setId(cabinetReportExcp.getId());
                        updateCabinetReportExcp.setBarCode(batteryUpdateDto.getBarCode());
                        updateCabinetReportExcp.setUtime(new Date());
                        cabinetReportExcpService.updateById(updateCabinetReportExcp);
                    }

                }
                EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
                wrapper.eq("bar_code",batteryUpdateDto.getBarCode());
                DmsBattery batteryDevice = selectOne(wrapper);
                Integer batteryStatus = batteryUpdateDto.getBatteryStatus();
                if (Objects.isNull(batteryDevice)){
                    batteryDevice = new DmsBattery();
                    batteryDevice.setRemark(batteryUpdateDto.getRemark());
                    batteryDevice.setStatus(batteryUpdateDto.getBatteryStatus());
                    batteryDevice.setBarCode(batteryUpdateDto.getBarCode());
                    batteryDevice.setCountry("中国");
                    batteryDevice.setProvince(cabinetDevice.getProvince());
                    batteryDevice.setCity(cabinetDevice.getCity());
                    batteryDevice.setCtime(new Date());
                    batteryDevice.setCabinetMac(cabinetMac);
                    batteryDevice.setCabinetDoor(batteryUpdateDto.getCabinetIndex());
                    batteryDevice.setUtime(new Date());
                    batteryDevice.setOrderNo(batteryUpdateDto.getOrderNo());
                    batteryDevice.setSno(generatetBatteryDeviceSno());
                    batteryDevice.setSource(batteryUpdateDto.getSource());

                    // 根据不同状态 set 负责人
                    if(BatteryStatus.SERVICE_CABINET.getCode().equals(batteryStatus) && BatteryStatus.SERVICE_ORDER.getCode().equals(batteryStatus)){
                        // 放入到柜子中替换当前负责人为柜子的负责人
                        DmsUserBindCabinet bindCabinet = userBindCabinetService.getUserBindCabinetRecordByCabinetMac(cabinetMac);
                        Integer userId = null;
                        //如果当前柜子无负责人 设置电池的负责人为空
                        if(Objects.nonNull (bindCabinet)){
                            userId = bindCabinet.getUserId();
                            batteryDevice.setUserId(userId);
                        }

                    } else if (BatteryStatus.SERVICE_ORDER_END.getCode().equals(batteryStatus)){
//                            try{
//                                SysUser currentUser = sysUserService.getCurrentUser();
//                                String mobile = currentUser.getMobile();
//                                DmsUser dmsUser = dmsUserService.getUserByMobile(mobile);
//                                if(Objects.nonNull(dmsUser)){
//                                    batteryDevice.setUserId(dmsUser.getId());
//                                }
//                            }catch (Exception exception){
//                                logger.error ("获取系统用户异常="+exception.getMessage ());
//                            }
                    }

                    flag= insert(batteryDevice);
                }else {
                    DmsBattery updateBattey = new DmsBattery ( );
                    if (Objects.nonNull (cabinetDevice.getCity ( ))) {
                        if (!cabinetDevice.getCity ( ).equals (batteryDevice.getCity ( ))) {
                            updateBattey.setCity (cabinetDevice.getCity ( ));
                        }
                    }
                    updateBattey.setRemark (batteryUpdateDto.getRemark ( ));
                    updateBattey.setStatus (batteryUpdateDto.getBatteryStatus ( ));
                    updateBattey.setOrderNo(batteryUpdateDto.getOrderNo());
                    updateBattey.setCabinetDoor(batteryUpdateDto.getCabinetIndex());
                    updateBattey.setUtime(new Date());
                    updateBattey.setCabinetMac(cabinetMac);
                    updateBattey.setSno(batteryDevice.getSno());

                    //  set 负责人
                    if(BatteryStatus.SERVICE_CABINET.getCode().equals(batteryStatus) && BatteryStatus.SERVICE_ORDER.getCode().equals(batteryStatus)){
                        // 放入到柜子中替换当前负责人为柜子的负责人
                        DmsUserBindCabinet bindCabinet = userBindCabinetService.getUserBindCabinetRecordByCabinetMac(cabinetMac);
                        Integer userId = null;
                        //如果当前柜子无负责人 设置电池的负责人为空
                        if(Objects.nonNull (bindCabinet)){
                            userId = bindCabinet.getUserId();
                            batteryDevice.setUserId(userId);
                        }

                    } else if (BatteryStatus.SERVICE_ORDER_END.getCode().equals(batteryStatus)){
//                            try{
//                                SysUser currentUser = sysUserService.getCurrentUser();
//                                String mobile = currentUser.getMobile();
//                                DmsUser dmsUser = dmsUserService.getUserByMobile(mobile);
//                                if(Objects.nonNull(dmsUser)){
//                                    batteryDevice.setUserId(dmsUser.getId());
//                                }
//                            }catch (Exception exception){
//
//				    logger.error ("电池存在更新电池信息获取系统用户异常="+exception.getMessage ());
//				    exception.printStackTrace ();
//                            }

                    }

                    flag= (batteryDao.updateById(updateBattey).equals(1));
                }
            }
        }
        return flag;
    }

    /**
     * 更新dms电池的在线离线状态
     *
     * @param mac      设备Mac地址
     * @param did      机智云did
     * @param isOnline 在线状态
     * @return
     */
    @Override
    public boolean updateDmsBatteryOnOffLineStatus(String mac, String did, boolean isOnline) {
        return updateDmsBatteryOnOffLineStatus(mac, did, isOnline, null, null,null);
    }

    /**
     * 更新dms电池的在线离线状态
     * @param mac
     * @param did
     * @param isOnline
     * @return
     */
    @Override
    public boolean updateDmsBatteryOnOffLineStatus(String mac, String did, boolean isOnline, JSONObject kv) {
        return updateDmsBatteryOnOffLineStatus(mac,did,isOnline,null,null,kv);
    }

    /**
     * 查询电池是否有订单，疑似记录
     *
     * @param kv
     * @param mac
     */
    @Override
    public void findBatteryStatus(JSONObject kv, String mac,String datatime) {
        try {
            String barcode  = kv.getString("sn");
            byte[] bytes = Hex.decodeHex(barcode.toCharArray());
            barcode = new String(bytes).trim();
            if (barcode.isEmpty()) {
                logger.error("查询电池上报疑似丢失异常，kv={},mac={},电池条码为空", kv.toJSONString(),mac);
                return;
            }
            kv.put("sn",barcode);
            kv.put("battery_mac",mac);
            kv.put("ctime",datatime);
            DmsBattery dmsBattery = getBatteryByBarcode(barcode);
            if(Objects.nonNull(dmsBattery)){
                EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("order_status", 4)
                        .eq("bar_sn", barcode)
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                        .orderBy("ctime", false).last("limit 1");
                //查询订单状态
                OrderBase orderBase = orderBaseService.selectOne(entityWrapper);

                boolean isLoss =false;

                if (Objects.nonNull(orderBase)){
                    //有订单，不认为是丢失
                    return;
                }
                BatteryStatus batteryStatus= BatteryStatus.get(dmsBattery.getStatus());
                kv.put("status",batteryStatus.getCode());
                kv.put("statusDesc",batteryStatus.getDesc());
                //查询电池状态
                switch (batteryStatus) {
                    case SERVICE_CABINET:
                        isLoss = true;
                        break;
                    case SERVICE_ORDER:
                        isLoss = true;
                        break;
                    case SERVICE_ORDER_END:
                        isLoss = true;
                        break;
                    case UNKNOW:
                        isLoss = true;
                        break;
                    case SUSPICIOUS:
                        isLoss = true;
                        break;
                    default:
                        break;
                }

                //推送记录
                if(isLoss) {
                    batteryLogUtil.createDMSBatteryLossLog(kv);
                }
            }
        }catch (Exception ex){
            logger.error("查询电池上报疑似丢失异常，kv={},mac={},异常={}",kv.toJSONString(),mac,ex);
        }
        return;
    }

    /**
     * 更新dms电池的在线离线状态
     *
     * @param mac       设备Mac地址
     * @param did       机智云did
     * @param isOnline  在线状态
     * @param longitude 经度
     * @param latitude  维度
     * @return
     */
    public boolean updateDmsBatteryOnOffLineStatus(String mac, String did, boolean isOnline, BigDecimal longitude,
                                                   BigDecimal latitude,JSONObject kv) {
        DmsBattery dmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("mac", mac));
        boolean isUpdate = false;
        if (Objects.nonNull(dmsBattery)) {
            dmsBattery.setUtime(new Date());
            //如果设备为下线状态或者 did为空 修改dmsBattery表数据
            if (Objects.nonNull(dmsBattery.getOnlineStatus())) {
                if (isOnline && dmsBattery.getOnlineStatus().equals(DeviceOnlineStatus.OFFLINE.getCode())) {
                    dmsBattery.setOnlineStatus(DeviceOnlineStatus.ONLINE.getCode());
                    isUpdate = true;
                } else if (!isOnline && dmsBattery.getOnlineStatus().equals(DeviceOnlineStatus.ONLINE)) {
                    dmsBattery.setOnlineStatus(DeviceOnlineStatus.OFFLINE.getCode());
                    isUpdate = true;
                }
            }
            if (Objects.isNull(dmsBattery.getGizDid())) {
                dmsBattery.setGizDid(did);
                isUpdate = true;
            } else if (!dmsBattery.getGizDid().equals(did)) {
                dmsBattery.setGizDid(did);
                isUpdate = true;
            }
            if (Objects.nonNull(longitude)) {
                dmsBattery.setLongitude(longitude);
                isUpdate = true;
            }
            if (Objects.nonNull(latitude)) {
                dmsBattery.setLatitude(latitude);
                isUpdate = true;
            }
            if(Objects.nonNull(kv)){
                // 电池条码
                Integer battery_soh = 0;
                Integer battery_soc = 0;
                Integer Cycle_Counter = 0;
                Integer bat_temp = 0;
                try {
                    battery_soh = kv.getIntValue("battery_soh");
                    battery_soc = kv.getIntValue("battery_soc");
                    Cycle_Counter = kv.getIntValue("Cycle_Counter");
                    bat_temp = kv.getIntValue("bat_temp");
                } catch (Exception e) {
                    logger.error("电池预警：电池条码解析错误", e);
                    return false;
                }

                if(Objects.nonNull(battery_soh)){
                    dmsBattery.setBatterySoh(battery_soh);
                    isUpdate = true;
                }
                if(Objects.nonNull(Cycle_Counter)){
                    dmsBattery.setCycleCounter(Cycle_Counter);
                    isUpdate = true;
                }
                if(Objects.nonNull(bat_temp)){
                    dmsBattery.setBatTemp(bat_temp);
                    isUpdate = true;
                }
                if(Objects.nonNull(battery_soc)){
                    dmsBattery.setBatterySoc(battery_soc);
                    isUpdate = true;
                }
            }


            if (isUpdate) {
                // 电池打卡打卡上报添加电池日志log
//                Map<String,Object> map = new HashMap<>();
//                map.put("cabinetSno",offLineDevice.getSno());
//                map.put("cabinetName",offLineDevice.getName());
//                map.put("node", BatteryLogNode.CABINET_REPORT.getCode());
//                map.put("barCode",report.getBarcode());
//                BatteryLogUtil.createBatteryLog(BatteryLogType.CABINET_REPORT.getCode(),map);

                return updateById(dmsBattery);
            }

        }
        return false;
    }
    @Override
    public Page<UnableToReadSnCabinetListDto> unableToReadBatSnPage(Pageable<UnableToReadSnQueryDto> pageable) {
        UnableToReadSnQueryDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        List<String> querCabinetMac= new ArrayList<>();
        EntityWrapper<DmsUserBindCabinet> dmsUserBindCabinetEntityWrapper = new EntityWrapper<>();
        if (Objects.nonNull(queryDto.getBindCabinetUserName())){
            dmsUserBindCabinetEntityWrapper.like("user_name",queryDto.getBindCabinetUserName());
            dmsUserBindCabinetEntityWrapper.eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            List<DmsUserBindCabinet> bindCabinetUsers= userBindCabinetService.selectList(dmsUserBindCabinetEntityWrapper);

            for (DmsUserBindCabinet userBindCabinet:bindCabinetUsers) {
                querCabinetMac.add(userBindCabinet.getCabinetMac());
            }
        }

        Page<DmsCabinetReportExcp> queryPage = new Page<>(pageable.getCurrent(),pageable.getSize());
        EntityWrapper<DmsCabinetReportExcp>  cabinetReportExcpEntityWrapper = new EntityWrapper<>();
        if (Objects.nonNull(queryDto.getBindCabinetUserName())){
            cabinetReportExcpEntityWrapper.in("cabinet_mac",querCabinetMac);
        }

        if (Objects.nonNull(queryDto.getBindCabinetName())){
            cabinetReportExcpEntityWrapper.like("cabinet_name",queryDto.getBindCabinetName());
        }
        if (Objects.nonNull(queryDto.getBindCabinetProvince())){
            cabinetReportExcpEntityWrapper.eq("cabinet_province",queryDto.getBindCabinetProvince());
        }
        if (Objects.nonNull(queryDto.getBindCabinetCity())){
            cabinetReportExcpEntityWrapper.eq("cabinet_city",queryDto.getBindCabinetCity());
        }

        if (Objects.nonNull(queryDto.getStatus())){
            cabinetReportExcpEntityWrapper.eq("status",queryDto.getStatus());
        }

        if (Objects.nonNull(queryDto.getStartTime())){
            cabinetReportExcpEntityWrapper.gt("ctime",queryDto.getStartTime());
        }

        if (Objects.nonNull(queryDto.getEndTime())){
            cabinetReportExcpEntityWrapper.lt("ctime",queryDto.getEndTime());
        }

        Page<DmsCabinetReportExcp> reportExcpPage= cabinetReportExcpService.selectPage(queryPage,cabinetReportExcpEntityWrapper);

        List<UnableToReadSnCabinetListDto> resultRecords = new ArrayList<>();
        for (DmsCabinetReportExcp cabinetReportExcp:reportExcpPage.getRecords()) {
            UnableToReadSnCabinetListDto unableToReadSnCabinetListDto = new UnableToReadSnCabinetListDto();
            unableToReadSnCabinetListDto.setBarCode(cabinetReportExcp.getBarCode());
            unableToReadSnCabinetListDto.setCabinetName(cabinetReportExcp.getCabinetName());
            unableToReadSnCabinetListDto.setCabinetProvince(cabinetReportExcp.getCabinetProvince());
            unableToReadSnCabinetListDto.setCabinetCity(cabinetReportExcp.getCabinetCity());
            unableToReadSnCabinetListDto.setCabinetDoor(cabinetReportExcp.getCabinetDoor());
            DmsUserBindCabinet userBindCabinet = userBindCabinetService.getUserBindCabinetRecordByCabinetMac(cabinetReportExcp.getCabinetMac());
            if (Objects.isNull(userBindCabinet)){
                unableToReadSnCabinetListDto.setUserName("--");
            }else{
                unableToReadSnCabinetListDto.setUserName(userBindCabinet.getUserName());
            }

            unableToReadSnCabinetListDto.setUtime(cabinetReportExcp.getUtime());
            resultRecords.add(unableToReadSnCabinetListDto);
        }
        Page<UnableToReadSnCabinetListDto> unableToReadSnCabinetListDtoPage =new Page<>();
        unableToReadSnCabinetListDtoPage.setSize(pageable.getSize());
        unableToReadSnCabinetListDtoPage.setTotal(reportExcpPage.getTotal());
        if (Objects.nonNull(queryDto.getBindCabinetUserName())&&querCabinetMac.size()>0){
            unableToReadSnCabinetListDtoPage.setRecords(resultRecords);
        }else if (Objects.isNull(queryDto.getBindCabinetUserName())){
            unableToReadSnCabinetListDtoPage.setRecords(resultRecords);
        }


        return unableToReadSnCabinetListDtoPage;

    }

    @Override
    public List<BatteryListDto> findCodeByNull() {
        DmsUser user = dmsUserService.getCurrentUser();
        BatteryListDto batteryListDto = new BatteryListDto();
        batteryListDto.setUserId(user.getId());
        return batteryDao.findCodeByNull(batteryListDto);
    }

    @Override
    public boolean updatebarCode(BatteryListDto batteryListDto) {

        String updateBracode = batteryListDto.getBarCode();
        /*if(updateBracode!= null){
            //替换条码中KD为0Y
            updateBracode = updateBracode.replaceFirst("KD","0Y");
        }*/
        //验证是否是我们库中的电池
        DmsBattery dmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",updateBracode));
        if(dmsBattery == null){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERY_FREE_RECORDING);
        }

        //验证是否拥有当前电池bar_code
        DmsUser user = dmsUserService.getCurrentUser();
        if(user.getId().equals(dmsBattery.getUserId())){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERIES_ALREADY_IN_POSSESSION);
        }

        DmsBatteryLifeRecord dmsBatteryLifeRecord = batteryLifeRecordService.selectById(batteryListDto.getId());
        dmsBatteryLifeRecord.setBarCode(updateBracode);

        dmsBattery.setUserId(user.getId());
        if(dmsBatteryLifeRecord.getLifeStatus().equals(BatteryStatus.OPERATOR.getCode())){
            dmsBattery.setStatus(BatteryStatus.OPERATOR.getCode());
        }else if(dmsBatteryLifeRecord.getLifeStatus().equals(BatteryStatus.SERVICE_CABINET.getCode()))
            dmsBattery.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
        updateById(dmsBattery);

        return batteryLifeRecordService.updateById(dmsBatteryLifeRecord);
    }

    @Override
    public  String generatetBatteryDeviceSno() {
        String sno = RandomStringUtils.random(20, false, true);
        if (judgeSnoIsExist(sno)) {
            sno = RandomStringUtils.random(20, false, true);
        }
        return sno;
    }

    private  boolean judgeSnoIsExist(String sno) {
        DmsBattery deviceBattery = getBatteryBySno(sno);
        return !ParamUtil.isNullOrEmptyOrZero(deviceBattery);
    }


    @Override
    public DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException {
        DmsBatteryServiceImpl.DmsBatteryDataImport dmsBatteryDataImport = new DmsBatteryServiceImpl.DmsBatteryDataImport(is);
        dmsBatteryDataImport.read();
        return dmsBatteryDataImport.getResults();
    }

    @Override
    public boolean setOff(BatteryForQueryDto batteryForQueryDto) {
        SysUser sysUser = sysUserService.getCurrentUserOwner();
        String[] barCodes = batteryForQueryDto.getBarCodes();
        Boolean falg = false;
        for (String barcode : barCodes) {
            DmsBattery updateDmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("bar_code", barcode));
            if (updateDmsBattery == null) {
                LeaseException.throwSystemException(LeaseExceEnums.BATTERY_FREE_RECORDING);
            }
            updateDmsBattery.setCancellation(batteryForQueryDto.getIsCancellation());
            updateDmsBattery.setReasons(batteryForQueryDto.getReasons());
            updateDmsBattery.setCancellationTime(new Date());
            falg = updateById(updateDmsBattery);

            // 添加注销电池日志log
            Map<String,Object> map = new HashMap<>();
            map.put("barCode",updateDmsBattery.getBarCode());
            map.put("user_name",sysUser.getUsername());
            batteryLogUtil.createBatteryLog(BatteryLogType.CANCELLATION.getCode(),map);
        }

        return falg;
    }

    @Override
    public List<DmsBattery> getNotInOrderBattery() {
        return batteryDao.getNotInOrderBattery();
    }



    private class DmsBatteryDataImport extends SimpleDataImport {

        public DmsBatteryDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("dms_device_battery", xlsFile, DmsBattery.class);
        }

        public DmsBatteryDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("dms_device_battery", xlsFile, DmsBattery.class);
        }

        public DmsBatteryDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("dms_device_battery", xlsFile, DmsBattery.class);
        }

        @Override
        protected Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
            if (item == null || type == null) return null;
            Object val = super.getValue(item, type, content, secValue);
            if (val != null) return val;
            return content;
        }

        @Override
        protected void doImport(Object bean, int rowIdx) {
//            DmsBattery dmsBat = (DmsBattery) bean;
//
//            String barcode = dmsBat.getBarCode();
//
//            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
//            wrapper.eq("bar_code", barcode);
////                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
//            DmsBattery dmsBattery = selectOne(wrapper);
////            Date nowDate = new Date();
////            DmsUser  userOperator =  dmsUserService.getCurrentUser();
//            List<String> list = new ArrayList<>();
//            if (Objects.isNull(dmsBattery)) {
////                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
////                LeaseException.throwSystemException(LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage(),messqge);
//                list.add(dmsBat.getBarCode());
//                DeviceBattery deviceBattery = new DeviceBattery();
//                deviceBattery.setBarCode(barcode);
//                deviceBattery.setType(2);
//                deviceBatteryService.insert(deviceBattery);
//            } else {
//                DeviceBattery deviceBattery = new DeviceBattery();
//                deviceBattery.setBarCode(barcode);
//                deviceBattery.setType(1);
//                deviceBatteryService.insert(deviceBattery);
//
//                Date nowDate = new Date();
//                if (!Objects.nonNull(dmsBattery)) {
//                    String messqge = "第" + rowIdx + "行:barcode:" + dmsBat.getBarCode();
//                    LeaseException.throwSystemException(LeaseExceEnums.BATTERY_NOT_FOUND.getMessage(), messqge);
//                } else if (!dmsBattery.getStatus().equals(BatteryStatus.IN_WAREHOUSE.getCode())) {
//                    String messqge = "第" + rowIdx + "行:barcode:" + dmsBat.getBarCode();
//                    LeaseException.throwSystemException(LeaseExceEnums.STATE_NOT_ALLOWED.getMessage(), messqge);
//                } else {
//                    dmsBattery.setStatus(BatteryStatus.RETURNED_FACTORY.getCode());
//                    dmsBattery.setUserId(userOperator.getId());
//                    dmsBattery.setProvince(userOperator.getProvince());
//                    dmsBattery.setCity(userOperator.getCity());
//                    dmsBattery.setUtime(nowDate);
//                    result = updateById(dmsBattery);
//                    if (result) {
//                        DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
//                        batteryLifeRecord.setUserId(userOperator.getId());
//                        batteryLifeRecord.setBarCode(batteryLifeRecord.getBarCode());
//                        batteryLifeRecord.setLifeStatus(BatteryStatus.RETURNED_FACTORY.getCode());
//                        batteryLifeRecord.setCtime(nowDate);
//                        batteryLifeRecordService.insert(batteryLifeRecord);
//                    }
//            Date nowDate = new Date();
//            DmsUser  userOperator =  dmsUserService.getCurrentUser();
//            List<String> list = new ArrayList<>();
//            if(Objects.isNull(dmsBattery)){
////                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
////                LeaseException.throwSystemException(LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage(),messqge);
//                list.add(dmsBat.getBarCode());
//                DeviceBattery deviceBattery = new DeviceBattery();
//                deviceBattery.setBarCode(barcode);
//                deviceBattery.setType(2);
//                deviceBatteryService.insert(deviceBattery);
//            }else {
//                DeviceBattery deviceBattery = new DeviceBattery();
//                deviceBattery.setBarCode(barcode);
//                deviceBattery.setType(1);
//                deviceBatteryService.insert(deviceBattery);

////            Date nowDate = new Date();
////            DmsUser  userOperator =  dmsUserService.getCurrentUser();
//            List<String> list = new ArrayList<>();
//            if(Objects.isNull(dmsBattery)){
////                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
////                LeaseException.throwSystemException(LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage(),messqge);
//                list.add(dmsBat.getBarCode());
//                DeviceBattery deviceBattery = new DeviceBattery();
//                deviceBattery.setBarCode(barcode);
//                deviceBattery.setType(30);
//                deviceBatteryService.insert(deviceBattery);
//            }else {
//                DeviceBattery deviceBattery = new DeviceBattery();
//                deviceBattery.setBarCode(barcode);
//                deviceBattery.setType(31);
//                deviceBattery.setStatus(dmsBattery.getStatus());
//                deviceBattery.setCancellation(dmsBattery.getCancellation());
//                deviceBatteryService.insert(deviceBattery);
        }
//            ExportHelper<DeviceLoseQueryDto, String> helper = requestObject.getData();
//            export("电池丢失操作记录列表", helper, result.getRecords(), response);
//            boolean result = false;
//            if(StringUtils.isEmpty(barcode)){
//                LeaseException.throwSystemException(LeaseExceEnums.EMPTY_CODE);
//            }
//
//            if (barcode.length()<15 || barcode.length()>30 || !barcode.matches("((\\d)|([a-z])|([A-Z]))+")){
//                result =false;
//                //条码不符合规范
//                LeaseException.throwSystemException(LeaseExceEnums.INVALID_BARSN_CODE);
//            }
//
//            DmsUser  userOperator =  dmsUserService.getCurrentUser();
//            if (Objects.isNull(userOperator)){
//                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
//            }
//            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
//            wrapper.eq("bar_code",barcode)
//                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
//            DmsBattery dmsBattery = selectOne(wrapper);
//
//            Date nowDate = new Date();
//            if(!Objects.nonNull(dmsBattery)){
//                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
//                LeaseException.throwSystemException(LeaseExceEnums.BATTERY_NOT_FOUND.getMessage(),messqge);
//            }else if(!dmsBattery.getStatus().equals(BatteryStatus.IN_WAREHOUSE.getCode())){
//                String messqge = "第"+rowIdx+"行:barcode:"+dmsBat.getBarCode();
//                LeaseException.throwSystemException(LeaseExceEnums.STATE_NOT_ALLOWED.getMessage(),messqge);
//            }else{
//                dmsBattery.setStatus(BatteryStatus.RETURNED_FACTORY.getCode());
//                dmsBattery.setUserId(userOperator.getId());
//                dmsBattery.setProvince(userOperator.getProvince());
//                dmsBattery.setCity(userOperator.getCity());
//                dmsBattery.setUtime(nowDate);
//                result = updateById(dmsBattery);
//                if (result){
//                    DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
//                    batteryLifeRecord.setUserId(userOperator.getId());
//                    batteryLifeRecord.setBarCode(batteryLifeRecord.getBarCode());
//                    batteryLifeRecord.setLifeStatus(BatteryStatus.RETURNED_FACTORY.getCode());
//                    batteryLifeRecord.setCtime(nowDate);
//                    batteryLifeRecordService.insert(batteryLifeRecord);
//                }
//            }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }


    @Override
    public void lostBttery() throws ParseException {
        List<DmsBattery> list = getNotInOrderBattery();
        List<LostBatteryDto> lostBatteryDtos = new ArrayList<>();
        for(DmsBattery dmsBattery :list ){
//            String mac = dmsBattery.getMac();
//            JSONObject status = null;
//            if(mac != null){
//                status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, mac);
//            }



            Integer userId = null ;
            String mobile = null;
            String userName= "";
            String person = "";
            String companyNmae = "--";
            Integer personId = null;
            String personMobile = "";
            //获取最后上报时间
//            if(status != null){
//                Date upTime = status.getDate("status_time");

            Date upTime = dmsBattery.getUtime();
            long hour = DateUtil.differentDaysByMillisecond(new Date(),upTime);
            if(hour < 15){
                continue;
            }
            OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                    .eq("bar_sn",dmsBattery.getBarCode())
                    .orderBy("ctime",false).last("limit 1"));
            if(orderBase != null){
                userId = orderBase.getUserId();
                User user = userService.selectById(userId);
                if(Objects.isNull(user)){
                    continue;
                }
                mobile = user.getMobile();
                userName = user.getNickname();
                //判断是否企业用户
                CompanyUser companyUser = companyUserService.getCompanyUser(userId);
                if(Objects.nonNull(companyUser)){
                    companyNmae = companyUser.getCompanyName();
                }
            }
            DmsUser dmsUser = dmsUserService.selectById(dmsBattery.getUserId());
            if(dmsUser != null){
                personId = dmsUser.getId();
                personMobile = dmsUser.getMobile();
                person = dmsUser.getUsername();
            }

//                if(orderBase == null && dmsUser == null){
//                    continue;
//                }
//                    if(Objects.isNull(dmsUser)){
//                        continue;
//                    }
//                }

            if(hour > 15 && hour < 24){
                //判断二次失联再次发送短信
                if(dmsBattery.getShortStatus().equals(IsTrueEnum.TRUE.getCode())){
                    if(dmsBattery.getMailStatus().equals(IsTrueEnum.TRUE.getCode())){
                        int[] days = DateUtil.getTimeIntervalArray(new Date() ,dmsBattery.getMailTime());
                        int d = days[2];
                        if(d >= 0 && d < 11){
                            continue;
                        }
                    }else{
                        continue;
                    }
                }
//                    sendingSMS(dmsBattery,mobile);
                logger.warn("发送短信{}", mobile);
            }else if(hour >= 24){
                //判断二次失联再次发送邮件
                if(dmsBattery.getMailStatus().equals(IsTrueEnum.TRUE.getCode())){
                    int[] days = DateUtil.getTimeIntervalArray(new Date() ,dmsBattery.getMailTime());
                    int d = days[2];
                    if(d >= 0 && d < 11){
                        continue;
                    }
                }
                LostBatteryDto lostBatteryDto = new LostBatteryDto();
                lostBatteryDto.setBarCode(dmsBattery.getBarCode());
                lostBatteryDto.setMoblie(mobile);
                lostBatteryDto.setFinalTime(upTime);
                lostBatteryDto.setNowDate(new Date());
                lostBatteryDto.setStatus(BatteryStatus.get(dmsBattery.getStatus()).getDesc());
                lostBatteryDto.setUserId(userId);
                lostBatteryDto.setUserName(userName==""?"--":userName);
                lostBatteryDto.setPerson(person==""?"--":person);
                lostBatteryDto.setCompanyNmae(companyNmae);
                lostBatteryDto.setPersonId(personId);
                lostBatteryDto.setPersonMobile(personMobile);

                dmsBattery.setMailStatus(IsTrueEnum.TRUE.getCode());
                dmsBattery.setMailTime(new Date());
                updateById(dmsBattery);
                lostBatteryDtos.add(lostBatteryDto);
            }
//            }else{ //如果一次都没有上报过 直接判断为大于24小时
//                DmsUser dmsUser = dmsUserService.selectById(dmsBattery.getUserId());
//                lostBatteryDto.setBarCode(dmsBattery.getBarCode());
//                if(Objects.isNull(dmsUser)){
//                    lostBatteryDto.setMoblie(null);
//                    lostBatteryDto.setPerson(null);
//                }else{
//                    lostBatteryDto.setMoblie(dmsUser.getMobile());
//                    lostBatteryDto.setPerson(dmsUser.getUsername());
//                }
//                lostBatteryDto.setNowDate(new Date());
//                lostBatteryDto.setStatus(BatteryStatus.get(dmsBattery.getStatus()).getDesc());
//                lostBatteryDto.setCompanyNmae(companyNmae);
//
//
//                dmsBattery.setMailStatus(IsTrueEnum.TRUE.getCode());
//                dmsBattery.setMailTime(new Date());
//                updateById(dmsBattery);
//            }

        }
        if(lostBatteryDtos.size() > 0){
            sendMessage(lostBatteryDtos);
        }
    }


    @Override
    public List<ScanBatteryResultDto> first(ScanBatteryDto batteryDto) {
        DmsUser userOperator = dmsUserService.getCurrentUser();
        boolean result = false;
        String failDesc="";
        Integer i = 0;
        Integer isTrue = 0;
        List<ScanBatteryResultDto> list = new ArrayList<>();
        //从reids里获取当前次数
        Integer depotId =  userOperator.getDepotId();
        if(depotId == null){
            LeaseException.throwSystemException(LeaseExceEnums.BUNDLED_WAREHOUSE);
        }

        String bat = "T"+DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
        Integer num = redisService.getDmsBatch(bat+depotId) == null ? 0:redisService.getDmsBatch(bat+depotId);
        String key = bat+depotId.toString();
        redisService.cacheDmsBatch(key,num+1);
        String batch = bat + NumberUtil.threeNumber(num);

        DmsPlan dmsPlan = dmsPlanService.selectById(batteryDto.getPlanId());
        //判断首次入库计划数量是否小于实际首次入库数量
        if(batteryDto.getBraCodes().length > dmsPlan.getApprovalNum() ||
                batteryDto.getBraCodes().length > dmsPlan.getApprovalNum() - dmsPlan.getAlreadyNum()){
            LeaseException.throwSystemException(LeaseExceEnums.OVERRUN_OF_PLANNED_BATCHES);
        }

        //首次入库电池
        for (String barcode : batteryDto.getBraCodes()){
            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barcode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            DmsBattery dmsBattery = selectOne(wrapper);
            if(!userOperator.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
                failDesc = LeaseExceEnums.UNAUTHORIZED_OPERATION.getMessage();
            }else if(dmsBattery != null && !dmsBattery.getStatus().equals(BatteryStatus.UNKNOW.getCode())){
                failDesc = LeaseExceEnums.WAREHOUSING.getMessage();
            }else{
                if(dmsBattery == null ){
                    //为空增加
                    dmsBattery = createDmsBattery(userOperator,barcode,true,batch,dmsPlan);
                    result = true;

                    // 添加电池日志

                    //首次入库添加电池log记录
                    DmsUser user = dmsUserService.getCurrentUser();
                    Map<String,Object> map = new HashMap<>();
                    map.put("userName",user.getUsername());
                    map.put("userId",user.getId());
                    map.put("node",BatteryLogNode.MAIN_WAREHOUSE.getCode());
                    map.put("depotId",depotId);
                    DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
                    map.put("depotName",dmsDepot.getDepotName());
                    map.put("barCode",dmsBattery.getBarCode());
                    map.put("batch",batch);
                    batteryLogUtil.createBatteryLog(BatteryLogType.FIRST_WAREHOUSING.getCode(),map);
                }
                if(result){
                    i++;
//                    isTrue = IsTrueEnum.TRUE.getCode();
                }
                createFirstDmsBatchList(barcode,batch,dmsBattery.getInitialTime(),userOperator.getDepotId());

                DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
                batteryLifeRecord.setUserId(userOperator.getId());
                batteryLifeRecord.setBarCode(barcode);
                batteryLifeRecord.setLifeStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                batteryLifeRecord.setCtime(new Date());
                batteryLifeRecordService.insert(batteryLifeRecord);
            }
            ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
            batteryResultDto.setBarCode(barcode);
            batteryResultDto.setResult(result);
            batteryResultDto.setFailDesc(failDesc);
            list.add(batteryResultDto);
        }
        if(result){
            DmsReceive dmsReceive = new DmsReceive();
            dmsReceive.setBatch(batch);
            dmsReceive.setCtime(new Date());
            dmsReceive.setAtualNum(i);
            // 首次入库电池不需要确认 默认为已确认
            dmsReceive.setStatus(DmsRecevieStatus.CONFIRMED.getType());
            dmsReceive.setSupplierId(dmsPlan.getSupplierId());
            dmsReceive.setSupplierName(dmsPlan.getSupplierName());
            dmsReceive.setType(DmsReceiveType.FIRST_WAREHOUSING.getType());
            dmsReceive.setUserId(userOperator.getId());
            dmsReceive.setUserName(userOperator.getUsername());
            dmsReceive.setDepotId(depotId);
            dmsReceive.setPlanId(dmsPlan.getId());
            dmsReceive.setPlanName(dmsPlan.getPlanName());
            dmsReceive.setPlanNum(batteryDto.getBraCodes().length);
            dmsReceive.setStockNum(i);
            dmsReceiveService.insert(dmsReceive);

            //保存进度数量
            dmsPlan.setAlreadyNum(dmsPlan.getAlreadyNum()+i);
            dmsPlanService.updateById(dmsPlan);
            //保存仓库入库数
            DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
            dmsDepot.setInStock(dmsDepot.getInStock()+i);
            dmsDepot.setStock(dmsDepot.getStock()+i);
            dmsDepotService.updateById(dmsDepot);
        }

        return list;
    }

    @Override
    public List<ScanBatteryResultDto> totalRework(ScanBatteryDto batteryDto) {
        DmsUser userOperator = dmsUserService.getCurrentUser();
        List<ScanBatteryResultDto> list = new ArrayList<>();
        boolean result;
        String failDesc;
        Integer i = 0;

        Integer depotId =  userOperator.getDepotId();
        String bat = "R"+DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
        Integer num = redisService.getDmsBatch(bat+depotId) == null ? 0:redisService.getDmsBatch(bat+depotId);
        redisService.cacheDmsBatch(bat+depotId.toString(),num+1);
        String batch = bat + NumberUtil.threeNumber(num);

        for (String barcode : batteryDto.getBraCodes()){
            boolean falg = false;
            failDesc = "";
            result = false;
            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barcode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            DmsBattery dmsBattery = selectOne(wrapper);

            DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                    .eq("bar_code",barcode)
                    .orderBy("id",false));
            if(Objects.nonNull(dmsBatchList) && dmsBatchList.getType().equals(BatchListType.RETURN_TO_STORAGE.getCode())){
                failDesc = LeaseExceEnums.RETURNED_FACTORY.getMessage();
            }else if(Objects.nonNull(dmsBatchList) && !dmsBatchList.getType().equals(BatchListType.RETURN_FACTORY_STORE_WAREHOUSE.getCode())){
                failDesc = LeaseExceEnums.NO_RECORD_RETURN_FROM_WAREHOUSE.getMessage();
            }else if(Objects.isNull(dmsBattery)){
                failDesc = LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage();
            }else if(!userOperator.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
                failDesc = LeaseExceEnums.UNAUTHORIZED_OPERATION.getMessage();
            }
//            else if(Objects.nonNull(dmsBatchList) && Objects.nonNull(dmsBattery)
//                    && dmsBattery.getStatus().equals(BatteryStatus.RETURNED_FACTORY.getCode())) {
//                failDesc = LeaseExceEnums.RETURNED_FACTORY.getMessage();
//            }
            else {
                dmsBattery.setBatch(batch);
                dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                dmsBattery.setUserId(dmsUserService.getCurrentUser().getId());
                dmsBattery.setUtime(new Date());
                dmsBattery.setDepotId(userOperator.getDepotId());
                falg = updateById(dmsBattery);
            }
            if(falg){
                i++;
                result = true;
                createTotalReworkDmsBatchList(barcode,batch,Objects.isNull(dmsBattery) == true?null:dmsBattery.getInitialTime(),userOperator.getDepotId());

                Map<String,Object> map = new HashMap<>();
                map.put("userName",userOperator.getUsername());
                map.put("userId",userOperator.getId());
                map.put("depotId",dmsBattery.getDepotId());
                map.put("depotName",dmsDepotService.selectById(depotId).getDepotName());
                map.put("barCode",barcode);
                map.put("batch",batch);
                map.put("node",BatteryLogNode.MAIN_WAREHOUSE.getCode());
                batteryLogUtil.createBatteryLog(BatteryLogType.TOTAL_WAREHOUSE_STORAGE.getCode(),map);

                DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
                batteryLifeRecord.setUserId(userOperator.getId());
                batteryLifeRecord.setBarCode(barcode);
                batteryLifeRecord.setLifeStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                batteryLifeRecord.setCtime(new Date());
                batteryLifeRecordService.insert(batteryLifeRecord);
            }
            ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
            batteryResultDto.setBarCode(barcode);
            batteryResultDto.setResult(result);
            batteryResultDto.setFailDesc(failDesc);
            list.add(batteryResultDto);

        }
        if(i > 0){
            DmsReceive dmsReceive = new DmsReceive();
            dmsReceive.setBatch(batch);
            dmsReceive.setCtime(new Date());
            dmsReceive.setAtualNum(i);
            dmsReceive.setStatus(DmsRecevieStatus.CONFIRMED.getType());
            dmsReceive.setType(DmsReceiveType.RETURN_MAIN_WAREHOUSE.getType());
            dmsReceive.setUserId(userOperator.getId());
            dmsReceive.setUserName(userOperator.getUsername());
            dmsReceive.setDepotId(depotId);
            dmsReceive.setStockNum(i);
            dmsReceive.setPlanNum(batteryDto.getBraCodes().length);
            dmsReceiveService.insert(dmsReceive);

            //保存仓库入库数
            DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
            dmsDepot.setInStock(dmsDepot.getInStock()+i);
            dmsDepot.setStock(dmsDepot.getStock()+i);
            dmsDepotService.updateById(dmsDepot);


        }

        return list;
    }

    @Override
    public List<ScanBatteryResultDto> subRepair(ScanBatteryDto batteryDto) {
        DmsUser userOperator = dmsUserService.getCurrentUser();
        List<ScanBatteryResultDto> list = new ArrayList<>();
        Integer i = 0;
        boolean falg;
        Integer depotId =  userOperator.getDepotId();
        String bat = "B"+DateUtil.getYer()+"-"+DateUtil.getMonth()+DateUtil.getDay();
        Integer num = redisService.getDmsBatch(bat+depotId) == null ? 0:redisService.getDmsBatch(bat+depotId);
        String odBatch = null;
        if(num > 0){
            odBatch = bat + NumberUtil.threeNumber(num-1);
        }
        String batch = bat + NumberUtil.threeNumber(num);

        for (String barcode : batteryDto.getBraCodes()){
            boolean result = true;
            falg = false;
            String failDesc="";
            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barcode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            DmsBattery dmsBattery = selectOne(wrapper);
            OrderBase orderBase = null;
            if(Objects.nonNull(dmsBattery)){
                orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                        .eq("bar_sn",dmsBattery.getBarCode()));
            }
            DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                    .eq("bar_code",barcode)
                    .eq("type",BatchListType.OUT_OF_STOCK.getCode())
                    .orderBy("id",false));
//            .eq("status",OrderStatus.)
            if(Objects.isNull(dmsBattery)) {
                failDesc = LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage();
                result = false;
            }else if(Objects.isNull(orderBase) && dmsBattery.getInitialTime() == null){
                failDesc = LeaseExceEnums.UNFIRST_CHANCE.getMessage();
                result = false;
            }else{
                DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("batch", odBatch)
                        .eq("bar_code", barcode));
                //判断电池是否还在仓库
                DmsBatchList batchList1 = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("bar_code",barcode)
                        .orderBy("id",false));
                if(Objects.nonNull(batchList1) && batchList1.getType().equals(BatchListType.RETURN_TO_STORAGE.getCode())){
                    failDesc = LeaseExceEnums.REPAIRED.getMessage();
                    result = false;
                }else if (dmsBatchList != null && dmsBatchList.getStatus().equals(IsTrueEnum.FALSE.getCode())) {
                    failDesc = LeaseExceEnums.REWORK.getMessage();
                    result = false;
                } else if (!dmsBattery.getStatus().equals(BatteryStatus.OPERATOR.getCode()) && dmsBatchList != null && dmsBatchList.getStatus().equals(IsTrueEnum.TRUE.getCode())) {
                    failDesc = LeaseExceEnums.REPAIRED.getMessage();
                    result = false;
                }else if(Objects.isNull(orderBase)){
                    if(Objects.nonNull(dmsBattery.getBatch())){
                        if(Objects.nonNull(batchList)){
                            if((Objects.isNull(batchList.getOutType())
                                    || !batchList.getOutType().equals(OutStockType.OUTBOUND_OPERATION.getCode())
                                    || batchList.getOutStatus().equals(OutStockStatus.TO_BE_CONFIRMED.getCode()))){
                                failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                                result = false;
                            }
                        }else{
                            failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                            result = false;
                        }
                    }else if(Objects.isNull(dmsBattery.getBatch())
                            && !dmsBattery.getStatus().equals(BatteryStatus.SERVICE_CABINET.getCode())){
                        failDesc = LeaseExceEnums.NO_BATTERY_RECORD.getMessage();
                        result = false;
                    }
                }else if(Objects.nonNull(orderBase)){
                    if(Objects.nonNull(dmsBattery.getBatch())){
                        if(Objects.nonNull(batchList)){
                            if(Objects.isNull(batchList.getOutType())
                                    || !batchList.getOutType().equals(OutStockType.OUTBOUND_OPERATION.getCode())
                                    || batchList.getOutStatus().equals(OutStockStatus.TO_BE_CONFIRMED.getCode())){
                                failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                                result = false;
                            }
                        }else{
                            failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                            result = false;
                        }
                    }
                }


                if(result){
                    redisService.cacheDmsBatch(bat+depotId.toString(),num+1);
                    dmsBattery.setBatch(batch);
                    dmsBattery.setDepotId(userOperator.getDepotId());
                    dmsBattery.setUserId(null);
                    dmsBattery.setUtime(new Date());
                    dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                    falg = updateById(dmsBattery);
                }
            }
            if(falg){
                result = true;
                i++;
                createTotalReworkDmsBatchList(barcode,batch,Objects.isNull(dmsBattery) == true?null
                        :dmsBattery.getInitialTime(),userOperator.getDepotId());

                DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
                batteryLifeRecord.setUserId(userOperator.getId());
                batteryLifeRecord.setBarCode(barcode);
                batteryLifeRecord.setLifeStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                batteryLifeRecord.setCtime(new Date());
                batteryLifeRecordService.insert(batteryLifeRecord);
            }

            ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
            batteryResultDto.setBarCode(barcode);
            batteryResultDto.setResult(result);
            batteryResultDto.setFailDesc(failDesc);
            list.add(batteryResultDto);
        }
        if(i > 0){
            DmsReceive dmsReceive = new DmsReceive();
            dmsReceive.setBatch(batch);
            dmsReceive.setCtime(new Date());
            dmsReceive.setPlanNum(batteryDto.getBraCodes().length);
            dmsReceive.setAtualNum(i);
            dmsReceive.setStatus(DmsRecevieStatus.CONFIRMED.getType());
            dmsReceive.setType(DmsReceiveType.SEPARATE_WAREHOUSES_RETURN_FACTORIES.getType());
            dmsReceive.setUserId(userOperator.getId());
            dmsReceive.setUserName(userOperator.getUsername());
            dmsReceive.setDepotId(depotId);
            dmsReceive.setStockNum(i);
            dmsReceiveService.insert(dmsReceive);

            //保存仓库入库数
            DmsDepot dmsDepot = dmsDepotService.selectById(depotId);
            dmsDepot.setInStock(dmsDepot.getInStock()+i);
            dmsDepot.setStock(dmsDepot.getStock()+i);
            dmsDepotService.updateById(dmsDepot);
        }

        return list;
    }

    @Override
    public List<ScanBatteryResultDto> addBattery(ScanBatteryDto batteryDto) {
        DmsUser userOperator = dmsUserService.getCurrentUser();
        List<ScanBatteryResultDto> list = new ArrayList<>();
        boolean result;
        String failDesc;
        int i = 0;
        String odBatch = null;

        DmsReceive dmsReceive = dmsReceiveService.selectOne(new EntityWrapper<DmsReceive>()
                .eq("batch",batteryDto.getBatch())
                .eq("depot_id",userOperator.getDepotId()));
        DmsPlan dmsPlan = dmsPlanService.selectById(dmsReceive.getPlanId());
        if(Objects.nonNull(dmsPlan) && dmsPlan.getApprovalNum()-dmsPlan.getAlreadyNum() < batteryDto.getBraCodes().length){
            LeaseException.throwSystemException(LeaseExceEnums.ACTUALLY_EXCEEDING_THE_PLAN);
        }
        for (String barcode : batteryDto.getBraCodes()){
            result = true;
            failDesc="";
            EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
            wrapper.eq("bar_code",barcode)
                    .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
            DmsBattery dmsBattery = selectOne(wrapper);

            OrderBase orderBase = null;
            if(Objects.nonNull(dmsBattery)){
                orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                        .eq("bar_sn",dmsBattery.getBarCode()));
            }

            if(dmsReceive.getType().equals(DmsReceiveType.FIRST_WAREHOUSING.getType())){
                if(dmsBattery != null){
                    failDesc = LeaseExceEnums.WAREHOUSING.getMessage();
                    result = false;
                }else {
                    dmsBattery = createDmsBattery(userOperator,barcode,true,dmsReceive.getBatch(),dmsPlan);
                }
            }else if(dmsReceive.getType().equals(DmsReceiveType.TOTAL_WAREHOUSING.getType())){
                if(dmsBattery.getBatch() == null){
                    failDesc = LeaseExceEnums.UNFIRST_CHANCE.getMessage();
                    result = false;
                }
            }else if(dmsReceive.getType().equals(DmsReceiveType.RETURN_MAIN_WAREHOUSE.getType())){
                DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("batch", dmsReceive.getBatch())
                        .eq("bar_code", barcode));

                DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("bar_code",barcode).orderBy("id",false));
                if(Objects.isNull(dmsBattery)){
                    failDesc = LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage();
                    result = false;
                }else if(Objects.nonNull(dmsBattery) && dmsBattery.getStatus()
                        .equals(BatteryStatus.SERVICE_ORDER.getCode())){
                    failDesc = LeaseExceEnums.ORDER_FORM.getMessage();
                    result = false;
                }else if(Objects.nonNull(dmsBatchList) && dmsBatchList.getStatus().equals(IsTrueEnum.TRUE.getCode())) {
                    failDesc = LeaseExceEnums.STORED.getMessage();
                    result = false;
                }else if(Objects.nonNull(batchList) && !batchList.getType()
                        .equals(BatchListType.RETURN_FACTORY_STORE_WAREHOUSE.getCode())){
                    failDesc = LeaseExceEnums.NO_DEPOSIT_RECORD.getMessage();
                    result = false;
                }
              /* }else if(Objects.nonNull(dmsBatchList) && dmsBatchList.getStatus().equals(IsTrueEnum.FALSE.getCode())){
                   failDesc = LeaseExceEnums.REWORK.getMessage();
                   result = false;
               }*/
            }else if(dmsReceive.getType().equals(DmsReceiveType.SEPARATE_WAREHOUSES_RETURN_FACTORIES.getType())){
                if(Objects.isNull(dmsBattery)){
                    failDesc = LeaseExceEnums.BATTERIES_DO_NOT_EXIS.getMessage();
                    result = false;
                }else if(Objects.isNull(orderBase) && dmsBattery.getInitialTime() == null){
                    failDesc = LeaseExceEnums.UNFIRST_CHANCE.getMessage();
                    result = false;
                }else {
                    DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                            .eq("batch", odBatch)
                            .eq("bar_code", barcode));
                    if(Objects.isNull(dmsBatchList)){
                        dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                                .eq("batch", dmsReceive.getBatch())
                                .eq("bar_code", barcode));
                    }
                    DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                            .eq("bar_code",barcode)
                            .eq("type",BatchListType.OUT_OF_STOCK.getCode())
                            .eq("status",IsTrueEnum.TRUE.getCode())
                            .orderBy("id",false));

                    DmsBatchList batchList1 = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                            .eq("bar_code",barcode)
                            .orderBy("id",false));
                    if(Objects.nonNull(batchList1) && batchList1.getType().equals(BatchListType.RETURN_TO_STORAGE.getCode())){
                        failDesc = LeaseExceEnums.REPAIRED.getMessage();
                        result = false;
                    }else if (dmsBatchList != null && dmsBatchList.getStatus().equals(IsTrueEnum.FALSE.getCode())) {
                        failDesc = LeaseExceEnums.REWORK.getMessage();
                        result = false;
                    } else if (!dmsBattery.getStatus().equals(BatteryStatus.OPERATOR.getCode()) && dmsBatchList != null && dmsBatchList.getStatus().equals(IsTrueEnum.TRUE.getCode())) {
                        failDesc = LeaseExceEnums.REPAIRED.getMessage();
                        result = false;
                    } else if(Objects.isNull(orderBase)){
                        if(Objects.nonNull(dmsBattery.getBatch())){
                            if(Objects.nonNull(batchList)){
                                if((Objects.isNull(batchList.getOutType())
                                        || !batchList.getOutType().equals(OutStockType.OUTBOUND_OPERATION.getCode())
                                        || batchList.getOutStatus().equals(OutStockStatus.TO_BE_CONFIRMED.getCode()))){
                                    failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                                    result = false;
                                }
                            }else{
                                failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                                result = false;
                            }
                        }else if(Objects.isNull(dmsBattery.getBatch())
                                && !dmsBattery.getStatus().equals(BatteryStatus.SERVICE_CABINET.getCode())){
                            failDesc = LeaseExceEnums.NO_BATTERY_RECORD.getMessage();
                            result = false;
                        }
                    }else if(Objects.nonNull(orderBase)){
                        if(Objects.nonNull(dmsBattery.getBatch())){
                            if(Objects.nonNull(batchList)){
                                if(Objects.isNull(batchList.getOutType())
                                        || !batchList.getOutType().equals(OutStockType.OUTBOUND_OPERATION.getCode())
                                        || batchList.getOutStatus().equals(OutStockStatus.TO_BE_CONFIRMED.getCode())){
                                    failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                                    result = false;
                                }
                            }else{
                                failDesc = LeaseExceEnums.NO_DEPOT_OPERATION.getMessage();
                                result = false;
                            }
                        }
                    }
                }
            }

            if(result){
                dmsReceive.setAtualNum(dmsReceive.getAtualNum()+1);
                dmsReceive.setStockNum(dmsReceive.getStockNum()+1);
                dmsReceiveService.updateById(dmsReceive);
                if(dmsReceive.getType().equals(DmsReceiveType.FIRST_WAREHOUSING.getType())){
                    createFirstDmsBatchList(barcode,dmsReceive.getBatch(),dmsBattery.getInitialTime(),userOperator.getDepotId());
                }else if(dmsReceive.getType().equals(DmsReceiveType.RETURN_MAIN_WAREHOUSE.getType())
                        || dmsReceive.getType().equals(DmsReceiveType.SEPARATE_WAREHOUSES_RETURN_FACTORIES.getType())){
                    createTotalReworkDmsBatchList(barcode,dmsReceive.getBatch(),dmsBattery.getInitialTime(),userOperator.getDepotId());
                }else {
                    createDmsBatchList(barcode,dmsReceive.getBatch(),dmsBattery.getInitialTime(),userOperator.getDepotId());
                }
                dmsBattery.setBatch(batteryDto.getBatch());
                dmsBattery.setDepotId(userOperator.getDepotId());
                dmsBattery.setUserId(null);
                dmsBattery.setUtime(new Date());
                dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                updateById(dmsBattery);
                i++;
            }

            ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
            batteryResultDto.setBarCode(barcode);
            batteryResultDto.setResult(result);
            batteryResultDto.setFailDesc(failDesc);
            list.add(batteryResultDto);
        }
        if(i > 0){
            if(Objects.nonNull(dmsPlan)){
                dmsPlan.setAlreadyNum(dmsPlan.getAlreadyNum()+i);
                dmsPlanService.updateById(dmsPlan);
            }

            DmsDepot dmsDepot = dmsDepotService.selectById(userOperator.getDepotId());
            dmsDepot.setInStock(dmsDepot.getInStock()+i);
            dmsDepot.setStock(dmsDepot.getStock()+i);
            dmsDepotService.updateById(dmsDepot);
        }

        return list;
    }

    @Override
    public List<ScanBatteryResultDto> confirm(ScanBatteryDto batteryDto) {
        boolean result = true;
        int i = 0;
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        List<ScanBatteryResultDto> list = new ArrayList<>();
        String[] barcodes = batteryDto.getBraCodes();
        for(String barcode : barcodes){
            Integer depotId = 0;
            String failDesc="";
            String batch = "";
            String outBatch = "";
            String collect = "";
            DmsBatchList dmsBatchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                    .eq("bar_code",barcode)
                    .eq("batch",batteryDto.getBatch())
                    .eq("depot_id",dmsUser.getDepotId()));
            if(Objects.isNull(dmsBatchList)){
                failDesc = LeaseExceEnums.NO_DEPOSIT_RECORD.getMessage();
                result = false;
            }else if(dmsBatchList.getStatus().equals(IsTrueEnum.TRUE.getCode())){
                failDesc = LeaseExceEnums.CONFIRMED.getMessage();
                result = false;
            }else{
                dmsBatchList.setStatus(IsTrueEnum.TRUE.getCode());
                dmsBatchList.setUtime(new Date());
                dmsBatchListService.updateById(dmsBatchList);
                DmsBatchList batchList = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                        .eq("bar_code",barcode)
                        .eq("batch",dmsBatchList.getCirculationBatch()));
                if(Objects.nonNull(batchList)){
                    batchList.setOutStatus(OutStockStatus.CONFIRMED.getCode());
                    dmsBatchListService.updateById(batchList);

                    // 得到出库记录  修改状态
                    DmsBatchList dbl = dmsBatchListService.selectOne(new EntityWrapper<DmsBatchList>()
                            .eq("bar_code",barcode)
                            .eq("circulation_batch",batchList.getBatch())
                            .eq("out_status",OutStockStatus.TO_BE_CONFIRMED.getCode()));
                    dbl.setOutStatus(OutStockStatus.CONFIRMED.getCode());
                    dbl.setUtime(new Date());
                    DmsOutStock dmsOutStock = dmsOutStockService.selectOne(new EntityWrapper<DmsOutStock>()
                            .eq("batch",dbl.getBatch())
                            .eq("depot_id",dbl.getDepotId()));
                    dmsOutStock.setStatus(OutStockStatus.CONFIRMED.getCode());
                    dmsBatchListService.updateById(dbl);
                    dmsOutStockService.updateById(dmsOutStock);
                    batch = batchList.getBatch();
                    outBatch = dmsOutStock.getBatch();
                    collect = dmsOutStock.getCollect();
                }
                result = true;

                //修改电池状态
                DmsBattery dmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",barcode));
                dmsBattery.setDepotId(dmsBatchList.getDepotId());
                dmsBattery.setBatch(dmsBatchList.getBatch());
                dmsBattery.setUserId(dmsUser.getId());
                dmsBattery.setUtime(new Date());
                dmsBattery.setStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                updateById(dmsBattery);

                //修改仓库入库数量
                DmsDepot dmsDepot = dmsDepotService.selectById(dmsUser.getDepotId());
                dmsDepot.setInStock(dmsDepot.getInStock()+1);
                dmsDepot.setStock(dmsDepot.getStock()+1);
                dmsDepotService.updateById(dmsDepot);

                //修改出库仓库出库数量
                DmsDepot depot = dmsDepotService.selectById(batchList.getDepotId());
                depot.setStock(depot.getStock()-1);
                depot.setOutStock(depot.getOutStock()+1);
                dmsDepotService.updateById(depot);
                i++;


                DmsUser user = dmsUserService.getCurrentUser();
                Map<String,Object> map = new HashMap<>();
                // 添加出库流转记录

                map.put("userName",user.getUsername());
                map.put("userId",user.getId());
                map.put("depotId",dmsDepot.getId());
                map.put("depotName",dmsDepot.getDepotName());
                map.put("barCode",barcode);
                map.put("batch",outBatch);
                if(outBatch.startsWith("TO")){
                    map.put("node",BatteryLogNode.MAIN_WAREHOUSE.getCode());
                    batteryLogUtil.createBatteryLog(BatteryLogType.MAIN_WAREHOUSE_OUTLET.getCode(),map);
                } else if(outBatch.startsWith("SO")){
                    map.put("node",BatteryLogNode.SEPARATE_WAREHOUSE.getCode());
                    map.put("collect",collect);
                    batteryLogUtil.createBatteryLog(BatteryLogType.WAREHOUSE_OUT.getCode(),map);
                } else if(outBatch.startsWith("BO")){
                    map.put("node",BatteryLogNode.SEPARATE_WAREHOUSE.getCode());
                    batteryLogUtil.createBatteryLog(BatteryLogType.WAREHOUSE_OUTLET.getCode(),map);
                }
                // 避免排序 时间相同 睡眠1秒
                try {
                    Thread.currentThread().sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                // 添加入库流转记录
                map.clear();
                map.put("userName",user.getUsername());
                map.put("userId",user.getId());
                map.put("depotId",dmsDepot.getId());
                map.put("depotName",dmsDepot.getDepotName());
                map.put("barCode",barcode);
                map.put("batch",dmsBatchList.getBatch());
                if(dmsDepot.getDepotType().equals(0)){
                    map.put("node",BatteryLogNode.MAIN_WAREHOUSE.getCode());
                    batteryLogUtil.createBatteryLog(BatteryLogType.TOTAL_WAREHOUSE_STORAGE.getCode(),map);
                }else {
                    map.put("node",BatteryLogNode.SEPARATE_WAREHOUSE.getCode());
                    batteryLogUtil.createBatteryLog(BatteryLogType.WAREHOUSING_WAREHOUSE.getCode(),map);
                }

                DmsBatteryLifeRecord batteryLifeRecord = new DmsBatteryLifeRecord();
                batteryLifeRecord.setUserId(dmsUser.getId());
                batteryLifeRecord.setBarCode(dmsBatchList.getBarCode());
                batteryLifeRecord.setLifeStatus(BatteryStatus.IN_WAREHOUSE.getCode());
                batteryLifeRecord.setCtime(new Date());
                batteryLifeRecordService.insert(batteryLifeRecord);
            }
            ScanBatteryResultDto batteryResultDto = new ScanBatteryResultDto();
            batteryResultDto.setBarCode(barcode);
            batteryResultDto.setResult(result);
            batteryResultDto.setFailDesc(failDesc);
            list.add(batteryResultDto);


        }
        if(i > 0){
            // 修改入库记录
            DmsReceive dmsReceive = dmsReceiveService.selectOne(new EntityWrapper<DmsReceive>()
                    .eq("batch",batteryDto.getBatch())
                    .eq("depot_id",dmsUser.getDepotId())
                    .orderBy("id",false));
            dmsReceive.setStatus(DmsRecevieStatus.CONFIRMED.getType());
            dmsReceive.setStatusDate(new Date());
            dmsReceive.setConfirmId(dmsUser.getId());
            dmsReceive.setConfirmName(dmsUser.getUsername());
            dmsReceive.setStockNum(dmsReceive.getStockNum()+i);
            dmsReceive.setAtualNum(dmsReceive.getAtualNum()+i);
            dmsReceiveService.updateById(dmsReceive);

            // 修改出库记录
            DmsOutStock dmsOutStock = dmsOutStockService.selectOne(new EntityWrapper<DmsOutStock>()
                    .eq("batch",dmsReceive.getOutBatch()));
            if(Objects.nonNull(dmsOutStock)){
                dmsOutStock.setStatus(OutStockStatus.CONFIRMED.getCode());
                dmsOutStock.setConfirmDate(new Date());
//                    dmsOutStock.setNumber(dmsOutStock.getNumber()+i);
                dmsOutStockService.updateById(dmsOutStock);
            }
        }

        return list;
    }

    private void createDmsBatchList(String barcode,String batch ,Date initialTime, Integer depotId){
        DmsBatchList dmsBatchList = new DmsBatchList();
        dmsBatchList.setBarCode(barcode);
        dmsBatchList.setBatch(batch);
        dmsBatchList.setFirstTime(initialTime);
        dmsBatchList.setType(BatchListType.WAREHOUSING.getCode());
        dmsBatchList.setStatus(IsTrueEnum.FALSE.getCode());
        dmsBatchList.setDepotId(depotId);
        dmsBatchListService.insert(dmsBatchList);
    }

    private void createFirstDmsBatchList(String barcode,String batch ,Date initialTime, Integer depotId){
        DmsBatchList dmsBatchList = new DmsBatchList();
        dmsBatchList.setBarCode(barcode);
        dmsBatchList.setBatch(batch);
        dmsBatchList.setFirstTime(initialTime);
        dmsBatchList.setType(BatchListType.WAREHOUSING.getCode());
        dmsBatchList.setStatus(IsTrueEnum.TRUE.getCode());
        dmsBatchList.setDepotId(depotId);
        dmsBatchListService.insert(dmsBatchList);
    }

    private void createTotalReworkDmsBatchList(String barcode,String batch ,Date initialTime, Integer depotId){
        DmsBatchList dmsBatchList = new DmsBatchList();
        dmsBatchList.setBarCode(barcode);
        dmsBatchList.setBatch(batch);
        dmsBatchList.setFirstTime(initialTime);
        dmsBatchList.setType(BatchListType.RETURN_TO_STORAGE.getCode());
        dmsBatchList.setStatus(IsTrueEnum.TRUE.getCode());
        dmsBatchList.setDepotId(depotId);
        dmsBatchList.setUtime(new Date());
        dmsBatchListService.insert(dmsBatchList);
    }



    private void sendMessage(List<LostBatteryDto> list){
        FileOutputStream fileOutputStream ;
        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        Date date = new Date();
        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        String fileName = "电池失联数据"+fileTimeName.format(date) + ".xls";
        ExportHelper<OrderBaseOccupyDto, String> helper = new ExportHelper<>();

        String[] title = {"日期", "条码", "最后上报时间", "最后状态","最后关联人",

                "关联人电话",  "关联人微信","企业名称","电池负责人id","负责人联系电话","电池负责人","备注"};
        String[] properties = {"nowDate", "barCode", "finalTime", "status", "userId",
                "moblie",  "userName","companyNmae","personId","personMobile","person","remarks"};
        helper.setTitles(title);
        helper.setProperties(properties);
        try {
            String ExportFileTitleName = "默认";
            fileOutputStream = new FileOutputStream(filePath + fileName);
            ExportFileTitleName = fileName.substring(0, fileName.length() - 4);
            export(ExportFileTitleName, helper, list, fileOutputStream);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        String EmailTitle = fileName.substring(0, fileName.length() - 4);
        sendMail(EmailTitle, fileName, filePath);
    }

    public void sendMail(String EmailTtile, String fileName, String filePath) {
        //开始发送邮件
        MailOperation send = new MailOperation();
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";
        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getToLostEmailAddress();// 收件人
        logger.warn("to:{}", JSONObject.toJSONString(to));
//        String[] to = {"wangwei@qishihuandian.com"};// 收件人
        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getToLostCCEmailAddress();//抄送人
        logger.warn("toCC:{}", JSONObject.toJSONString(toCC));
        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        mb.attachFile(filePath+fileName);
        try {
            String res = send.sendMail(mb);
            System.out.println(res);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 发送短信
     * @param dmsBattery,mobile
     */
    private void sendingSMS(DmsBattery dmsBattery,String mobile){
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
//        String thawText = "尊敬的用户，您上一次使用的"+dmsBattery.getBarCode()+"电池可能归还失败，请及时确认归还电池。如不归还将会产生高额违约金，若有疑问请联系客服4008321832或联系业务专员：18310600164，谢谢！";


        String thawText = "尊敬的用户，您上一次使用的"+dmsBattery.getBarCode()+"电池可能归还失败，请及时确认归还电池。" +
                "如不归还会产生高额违约金，若有疑问请联系于专员：18823749993，谢谢！";
        Map<String, String> params = new HashedMap();
        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)){
            SmsApi.sendSms(apiKey, thawText,mobile,params);
        }else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)){
            SmsUtils.sendSms(apiKey, thawText,mobile,params);
        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            YunXinSmsUtils.sendSms(thawText, mobile, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.sendSms(thawText, mobile, params);
        }
        //发送短信添加发送标识
        dmsBattery.setShortStatus(IsTrueEnum.TRUE.getCode());
        batteryDao.updateById(dmsBattery);
    }


    private void export(String filename, ExportHelper<?, ?> helper, List<?> map, OutputStream os) {

        try {
            JxlExcelUtils.listToExcel(map, helper.getTitles(), helper.getProperties(), filename, os);

        } catch (ExcelException e) {
            logger.error(e.getMessage());
        }
    }

    @Override
    public List<ScanBatteryResultDto> batchOff(List<BatteryOffDto> list) {
        List<ScanBatteryResultDto> scanBatteryResultDtoList = new ArrayList<>();
        for(BatteryOffDto dto : list){
            String barCodes = dto.getBarCode();
            DmsBattery updateDmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("bar_code", barCodes));
            if (updateDmsBattery == null) {
                boolean result = false;
                String failDesc = "电池不存在";
                ScanBatteryResultDto sDto = new ScanBatteryResultDto();
                sDto.setResult(result);
                sDto.setBarCode(barCodes);
                sDto.setFailDesc(failDesc);
                scanBatteryResultDtoList.add(sDto);
                continue;
            } else {
                Boolean cancellation = updateDmsBattery.getCancellation();
                if(cancellation == false){
                    boolean result = false;
                    String failDesc = "电池已注销";
                    ScanBatteryResultDto sDto = new ScanBatteryResultDto();
                    sDto.setResult(result);
                    sDto.setBarCode(barCodes);
                    sDto.setFailDesc(failDesc);
                    scanBatteryResultDtoList.add(sDto);
                    continue;
                }
            }
            if(Objects.isNull(barCodes)){
                boolean result = false;
                String failDesc = "电池条码为空";
                ScanBatteryResultDto sDto = new ScanBatteryResultDto();
                sDto.setResult(result);
                sDto.setBarCode(barCodes);
                sDto.setFailDesc(failDesc);
                scanBatteryResultDtoList.add(sDto);
                continue;
            }
            updateDmsBattery.setCancellation(dto.getIsCancellation());
            updateDmsBattery.setReasons(dto.getReasons());
            updateDmsBattery.setCancellationTime(new Date());
            boolean flag = updateById(updateDmsBattery);
            if(flag){
                boolean result = true;
                String failDesc = "";
                ScanBatteryResultDto sDto = new ScanBatteryResultDto();
                sDto.setResult(result);
                sDto.setBarCode(barCodes);
                sDto.setFailDesc(failDesc);
                scanBatteryResultDtoList.add(sDto);
            } else {
                boolean result = false;
                String failDesc = "数据库操作异常";
                ScanBatteryResultDto sDto = new ScanBatteryResultDto();
                sDto.setResult(result);
                sDto.setBarCode(barCodes);
                sDto.setFailDesc(failDesc);
                scanBatteryResultDtoList.add(sDto);
            }
        }
        return scanBatteryResultDtoList;
    }

    @Override
    public void updateBatteryByCabinet2LogInPasswordOpt(BatteryInOutCabinet2UsePasswordOptDto inOutCabinet2UsePasswordOptDto) {

        List<BatteryInOutCabinetUserPasswordLoginDto> batteryInOutList =inOutCabinet2UsePasswordOptDto.getBatteryInOutList ();
        Device cabinetDevice = cabinetDeviceService.getDeviceByMac (inOutCabinet2UsePasswordOptDto.getCabinetMac ());
        String cabinet_mac = cabinetDevice.getMac ();
        batteryInOutList.forEach (batteryInOutCabinetUserPasswordLoginDto -> {
            String barSn = batteryInOutCabinetUserPasswordLoginDto.getBarSn ();
            Integer cabinet_door_no = batteryInOutCabinetUserPasswordLoginDto.getDoor_no ();
            String loginPassword = batteryInOutCabinetUserPasswordLoginDto.getCabinet_login_password ();
            Integer inOrOutType = batteryInOutCabinetUserPasswordLoginDto.getInOrOutType ();
            Date nowDate = new Date ();
//            if(BatteryInOutCabinetResultDto.CTRLTYPE_OUT.equals (inOrOutType)){
//                logger.error ("通过密码:{}操作:{}号仓 取出电池:{}",loginPassword,cabinet_door_no,barSn);
//            }else{
//                logger.error ("通过密码:{}操作:{}号仓 放入电池:{}",loginPassword,cabinet_door_no,barSn);
//            }

            String remark = "密码:"+loginPassword+"操作";

            EntityWrapper<DmsBattery> batteryEntityWrapper = new EntityWrapper<>();
            batteryEntityWrapper.eq("bar_code",barSn)
                    .orderBy ("ctime",false);
            DmsBattery battery =selectOne(batteryEntityWrapper);

            if (BatteryInOutCabinetResultDto.CTRLTYPE_OUT.equals (inOrOutType)){//从柜子的仓里面取出电池
                if (Objects.isNull(battery)){
                    battery = new DmsBattery();
                    battery.setSno(generatetBatteryDeviceSno());
                    battery.setCtime(nowDate);
                    battery.setBarCode(barSn);
                    battery.setStatus(BatteryStatus.OPERATOR.getCode());
                    battery.setCity(cabinetDevice.getCity());
                    battery.setProvince(cabinetDevice.getProvince());
                    battery.setUtime(nowDate);
                    battery.setCabinetMac(cabinet_mac);
                    battery.setCabinetDoor(cabinet_door_no);
                    battery.setSource(BatterySourceEnums.CABINET_REPORT.getCode());
                    battery.setRemark(remark+"取出");
                    insert(battery);
                }else{
                    DmsBattery batteryOutCabinetUpdate = new DmsBattery();
                    batteryOutCabinetUpdate.setSno(battery.getSno());
                    batteryOutCabinetUpdate.setBarCode(barSn);
                    batteryOutCabinetUpdate.setStatus(BatteryStatus.OPERATOR.getCode());
                    batteryOutCabinetUpdate.setCity(cabinetDevice.getCity());
                    batteryOutCabinetUpdate.setProvince(cabinetDevice.getProvince());
                    batteryOutCabinetUpdate.setUtime(new Date());
                    batteryOutCabinetUpdate.setCabinetMac(cabinet_mac);
                    batteryOutCabinetUpdate.setCabinetDoor(cabinet_door_no);
                    batteryOutCabinetUpdate.setSource(BatterySourceEnums.CABINET_REPORT.getCode());
                    batteryOutCabinetUpdate.setRemark(remark+"取出");
                    updateById(batteryOutCabinetUpdate);

                }
                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor ();
                deviceExtCabinetDoor.setMac (cabinetDevice.getMac ());
                deviceExtCabinetDoor.setSerial (cabinet_door_no);
                deviceExtCabinetDoor.setName (cabinetDevice.getName ());
                deviceExtCabinetDoor.setBarSn ("--");
                deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.PASSWORD_CABINET_SOURCE.getDesc ());
                deviceExtCabinetDoor.setElectricity (0);
                deviceExtCabinetDoor.setIsDeleted (DeleteStatus.NOT_DELETED.getCode ());
                deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo (deviceExtCabinetDoor);
            }else if (BatteryInOutCabinetResultDto.CTRLTYPE_IN.equals (inOrOutType)){//往柜子里面放入电池
                if (Objects.isNull(battery)){
                    battery = new DmsBattery();
                    battery.setSno(generatetBatteryDeviceSno());
                    battery.setBarCode(barSn);
                    battery.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
                    battery.setCity(cabinetDevice.getCity());
                    battery.setProvince(cabinetDevice.getProvince());

                    battery.setCtime(nowDate);
                    battery.setUtime(nowDate);
                    battery.setCabinetMac(cabinet_mac);
                    battery.setCabinetDoor(cabinet_door_no);
                    battery.setRemark(BatteryStatus.SERVICE_CABINET.getDesc());
                    battery.setRemark(remark+"放入");
                    battery.setSource(BatterySourceEnums.CABINET_REPORT.getCode());
                    insert(battery);
                }else{
                    DmsBattery batteryInCabinetUpdate = new DmsBattery();
                    batteryInCabinetUpdate.setSno(battery.getSno());
                    batteryInCabinetUpdate.setBarCode(barSn);
                    batteryInCabinetUpdate.setStatus(BatteryStatus.SERVICE_CABINET.getCode());
                    batteryInCabinetUpdate.setCity(cabinetDevice.getCity());
                    batteryInCabinetUpdate.setProvince(cabinetDevice.getProvince());
                    batteryInCabinetUpdate.setUtime(nowDate);
                    batteryInCabinetUpdate.setCabinetMac(cabinet_mac);
                    batteryInCabinetUpdate.setCabinetDoor(cabinet_door_no);
                    batteryInCabinetUpdate.setSource(BatterySourceEnums.CABINET_REPORT.getCode());
                    batteryInCabinetUpdate.setRemark(remark+"放入");
                    updateById(batteryInCabinetUpdate);
                }
                /**
                 * 柜子快照的逻辑会用到这里，放入到柜子的电池需要更新柜门仓位的信息
                 *
                 */
                DeviceExtCabinetDoor deviceExtCabinetDoor = new DeviceExtCabinetDoor ();
                deviceExtCabinetDoor.setMac (cabinetDevice.getMac ());
                deviceExtCabinetDoor.setSerial (cabinet_door_no);
                deviceExtCabinetDoor.setName (cabinetDevice.getName ());
                deviceExtCabinetDoor.setBarSn (barSn);
                deviceExtCabinetDoor.setBarsnOperation (BarsnOperation.PASSWORD_CABINET_SOURCE.getDesc ());
                deviceExtCabinetDoor.setElectricity (0);
                deviceExtCabinetDoor.setIsDeleted (DeleteStatus.NOT_DELETED.getCode ());
                deviceExtCabinetDoorService.updateCabinetDoorBatteryInfo (deviceExtCabinetDoor);

            }

        });



    }


    @Override
    public Integer getCountByCityAndDepotId(IndexDataQueryDto indexDataQueryDto) {
        //在册电池资产总数，含：库存（总分仓库）、BD暂存、换电柜中、订单中、返厂、丢失未注销
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.eq("is_cancellation",1);
        wrapper.eq("is_deleted",0);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(BatteryStatus.LOSS.getCode());
        list.add(BatteryStatus.RETURN_GOODS.getCode());
        list.add(BatteryStatus.INVALID.getCode());
        wrapper.notIn("status",list);
        setCondition(indexDataQueryDto,wrapper);
        Integer count = batteryDao.selectCount(wrapper);
        return count != null ? count : 0 ;
    }

    /**
     * 如果首页查询条件不为null，则set条件
     * @param indexDataQueryDto
     * @param wrapper
     * @return
     */
    private EntityWrapper<DmsBattery> setCondition(IndexDataQueryDto indexDataQueryDto,EntityWrapper<DmsBattery> wrapper){
        if(Objects.nonNull(indexDataQueryDto)){
            Integer merchantId = indexDataQueryDto.getMerchantId();
            Integer type = indexDataQueryDto.getType();
            String city = indexDataQueryDto.getCity();
            Date beginTime = indexDataQueryDto.getBeginTime();
            String province = indexDataQueryDto.getProvince();
            if(Objects.nonNull(beginTime)){
                wrapper.gt("initial_time",beginTime);
            }
            Date endTime = indexDataQueryDto.getEndTime();
            if(Objects.nonNull(endTime)){
                wrapper.le("initial_time",endTime);
            }
            if(Objects.nonNull(city)){
                wrapper.eq("city",city);
            }
            if(Objects.nonNull(province)){
                wrapper.eq("province",province);
            }
            if(Objects.nonNull(merchantId)){
                if (type == 0 ){  //供应商、租赁商
                    wrapper.eq("supplier_id",merchantId);
                }else if(type == 1 ){ //代理商、运营商
                    List<Integer> ids = dmsDepotService.getDepotIdByAscriptionId(merchantId, type);
                    wrapper.in("depot_id", ids);
                    //set 仓库id，方便后面查询有效电池数
                    indexDataQueryDto.setIds(ids);
                }else if(type == 2 ){ //代理商、运营商
                    List<Integer> ids = dmsDepotService.getDepotIdByAscriptionId(merchantId, type);
                    wrapper.in("depot_id", ids);
                    //set 仓库id，方便后面查询有效电池数
                    indexDataQueryDto.setIds(ids);
                }
            }

        }
        return wrapper;
    }

    @Override
    public List<String> getCity() {
        return batteryDao.getCity();
    }

    @Override
    public Integer getActiveBattery(IndexDataQueryDto indexDataQueryDto) {
        //柜子中,包括(2,4),订单中3，且使用时长大于3分钟
        // TODO 活跃电池数修改为与backend首页数据同步(dms_battry 附近30天有更新的数据)  2020-04-21
        /*ArrayList<Integer> list = new ArrayList<>();
        list.add(BatteryStatus.SERVICE_CABINET.getCode());
        list.add(BatteryStatus.SERVICE_ORDER_END.getCode());
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.in("status", list).eq("is_cancellation",1);
        setCondition(indexDataQueryDto,wrapper);
        int inCabinetNum = selectCount(wrapper);
        List<Integer> inOrderNum = batteryDao.getActiveTime(indexDataQueryDto);
        int activeBattery ;
        if(!ParamUtil.isNullOrEmptyOrZero(inOrderNum)){
            activeBattery = inCabinetNum + inOrderNum.size();
        } else {
            activeBattery = inCabinetNum;
        }*/
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -30);
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        indexDataQueryDto.setStartTime(simpleFormat.format(calendar.getTime()));
        Integer activeBattery = batteryDao.getActiveTime(indexDataQueryDto);
        return activeBattery;
    }

    @Override
    public Integer getLoss(IndexDataQueryDto indexDataQueryDto) {
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.eq("status", BatteryStatus.LOSS.getCode());
        wrapper.eq("is_cancellation", 1).eq("is_deleted", 0);
        setCondition(indexDataQueryDto,wrapper);
        return selectCount(wrapper);
    }

    @Override
    public Integer getFault(IndexDataQueryDto indexDataQueryDto) {
        List<Integer> list = batteryDao.getFault(indexDataQueryDto);
        if(ParamUtil.isNullOrEmptyOrZero(list)){
           return 0;
        }
        Integer faultNumber;
        if(list.size() == 1){
            faultNumber = list.get(0);
        } else {
            faultNumber = list.get(0) + list.get(1);
        }
        return faultNumber;
    }

    @Override
    public Integer getReclaim(IndexDataQueryDto indexDataQueryDto) {
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.eq("status", BatteryStatus.RECOVERY.getCode());
        wrapper.eq("is_cancellation", 1).eq("is_deleted", 0);
        setCondition(indexDataQueryDto,wrapper);
        return selectCount(wrapper);
    }

    @Override
    public Integer getCancellation(IndexDataQueryDto indexDataQueryDto) {
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.eq("is_cancellation", 0).eq("is_deleted", 0);
        setCondition(indexDataQueryDto,wrapper);
        return selectCount(wrapper);
    }

//    @Override
//    public List<PositionDto> getBatteryGeographyData(IndexDataQueryDto indexDataQueryDto) {
//        if(Objects.nonNull(indexDataQueryDto) && Objects.nonNull(indexDataQueryDto.getMerchantId()) ){
//            List<Integer> ids = dmsDepotService.getDepotIdByAscriptionId(indexDataQueryDto.getMerchantId());
//            indexDataQueryDto.setIds(ids);
//        }
//        List<PositionDto> dtos = batteryDao.getBatteryGeographyData(indexDataQueryDto);
//        return dtos;
//    }

    @Override
    public List<BatteryPositionDto> getBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto) {
        if(Objects.nonNull(indexDataQueryDto) && Objects.nonNull(indexDataQueryDto.getMerchantId())){
            List<Integer> ids = dmsDepotService.getDepotIdByAscriptionId(indexDataQueryDto.getMerchantId(), indexDataQueryDto.getType());
            indexDataQueryDto.setIds(ids);
        }
        List<BatteryPositionDto> list = batteryDao.getBatteryGeographyListData(indexDataQueryDto);
        return list;
    }

    @Override
    public List<BatteryPositionDto> getProvinceBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto) {
        if(Objects.nonNull(indexDataQueryDto)){
            List<Integer> ids = dmsDepotService.getDepotIdByAscriptionId(indexDataQueryDto.getMerchantId(), indexDataQueryDto.getType());
            indexDataQueryDto.setIds(ids);
        }
        List<BatteryPositionDto> list = batteryDao.getProvinceBatteryGeographyListData(indexDataQueryDto);
        return list;
    }

    @Override
    public Integer getCountBatteryByTime(Date time) {
        ArrayList<Integer> list = new ArrayList<>();
        list.add(BatteryStatus.IN_WAREHOUSE.getCode());
        list.add(BatteryStatus.OPERATOR.getCode());
        list.add(BatteryStatus.SERVICE_CABINET.getCode());
        list.add(BatteryStatus.SERVICE_ORDER.getCode());
        list.add(BatteryStatus.RETURNED_FACTORY.getCode());
        list.add(BatteryStatus.LOSS.getCode());
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper. in("status", list);
        wrapper.eq("is_cancellation",1);
        wrapper.le("initial_time",time);
        wrapper.eq("is_deleted",0);
        Integer count1 = batteryDao.selectCount(wrapper);
        count1 = count1 != null ? count1 : 0;

        //首次入库时间为null
        EntityWrapper<DmsBattery> wrapper2 = new EntityWrapper<>();
        wrapper2. in("status", list).eq("is_cancellation",1).isNull("initial_time").eq("is_deleted",0);
        Integer count2 = batteryDao.selectCount(wrapper2);
        count2 = count2 != null ? count2 : 0;
        return count1+count2;
    }

    @Override
    public Integer getAddBattery(String time) {
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        ArrayList<Integer> list = new ArrayList<>();
        list.add(BatteryStatus.IN_WAREHOUSE.getCode());
        list.add(BatteryStatus.OPERATOR.getCode());
        list.add(BatteryStatus.SERVICE_CABINET.getCode());
        list.add(BatteryStatus.SERVICE_ORDER.getCode());
        list.add(BatteryStatus.RETURNED_FACTORY.getCode());
        list.add(BatteryStatus.LOSS.getCode());
        wrapper. in("status", list);
        wrapper.eq("is_cancellation",1);
        wrapper.like("initial_time",time);
        wrapper.eq("is_deleted",0);
        int i = selectCount(wrapper);
        return i;
    }

    @Override
    public Integer getLoseBattery(String time) {
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.eq("status",BatteryStatus.LOSS.getCode());
        wrapper.like("utime",time);
        wrapper.eq("is_cancellation",1);
        wrapper.eq("is_deleted",0);
        return selectCount(wrapper);
    }

    @Override
    public BatteryDetailDto detail(String barcode) {
        Integer orders = orderBaseService.selectCount(new EntityWrapper<OrderBase>().eq("bar_sn",barcode)); //总订单数
        Integer validOrders = orderBaseService.selectCount(new EntityWrapper<OrderBase>()
                .ge("rental_duration",10)
                .eq("bar_sn",barcode));// 大于10分钟的有效订单数
        DmsBattery dmsBattery = selectOne(new EntityWrapper<DmsBattery>().eq("bar_code",barcode));  //的到当前电池

        if(Objects.isNull(dmsBattery)) {
            return null;
        }

        BatteryDetailDto batteryDetailDto = new BatteryDetailDto();

        batteryDetailDto.setCancellation(dmsBattery.getCancellation());
        if(dmsBattery.getStatus().equals(BatteryStatus.LOSS.getCode())){
            batteryDetailDto.setLossBat(true);
        }
        if(dmsBattery.getStatus().equals(BatteryStatus.OCCUPY.getCode())){
            batteryDetailDto.setOccupy(true);
        }
        batteryDetailDto.setUtime(dmsBattery.getUtime());
        batteryDetailDto.setCtime(dmsBattery.getCtime());
        batteryDetailDto.setInitialTime(dmsBattery.getInitialTime());
        batteryDetailDto.setOrders(orders);
        batteryDetailDto.setValidOrders(validOrders);
        batteryDetailDto.setBarCode(dmsBattery.getBarCode());
        batteryDetailDto.setMac(dmsBattery.getMac());
        batteryDetailDto.setSupplierName(dmsBattery.getSupplierName());
        batteryDetailDto.setLeaseholderName(dmsBattery.getLeaseholderName());
        batteryDetailDto.setOperatorName(dmsBattery.getOperatorName());
        batteryDetailDto.setInitiBatch(dmsBattery.getInitiBatch());
        if(Objects.nonNull(dmsBattery.getOnlineStatus())){
            if(dmsBattery.getOnlineStatus().equals(DeviceOnlineStatus.ONLINE.getCode())){
                batteryDetailDto.setOnlineStatus(true);
            }else {
                batteryDetailDto.setOnlineStatus(false);
            }
        }else {
            batteryDetailDto.setOnlineStatus(false);
        }

        if(Objects.isNull(dmsBattery.getGizDid())){
//            LeaseException.throwSystemException(LeaseExceEnums.INVALID_DID);
        }else {
            DeviceAddressModel model = DeviceControlAPI.getDeviceGpsStandardProtocol(SpecialProduct.BOLIWEI_BATTERY_PK, dmsBattery.getGizDid());
            batteryDetailDto.setDeviceAddressModel(model);
        }

        if(Objects.nonNull(dmsBattery.getMac())){
            String productKey = "7245c275e5f445d8beb4d51175828561";
            JSONObject jsonObject = redisService.getDeviceCurrentStatus(productKey, dmsBattery.getMac());
            if(Objects.nonNull(jsonObject)){
                try {
                    Integer soh = jsonObject.getInteger("battery_soh");
                    Integer counter =  jsonObject.getInteger("Cycle_Counter");
                    Integer soc = jsonObject.getInteger("battery_soc");
                    Integer temp = jsonObject.getInteger("bat_temp");

                    batteryDetailDto.setBatterySoc(soh);
                    batteryDetailDto.setBatterySoh(soc);
                    batteryDetailDto.setFrequency(counter);
                    batteryDetailDto.setBatTemp(temp);

                    dmsBattery.setBatterySoh(soh);
                    dmsBattery.setCycleCounter(counter);
                    dmsBattery.setBatterySoc(soc);
                    dmsBattery.setBatTemp(temp);
                    updateById(dmsBattery);

                } catch (Exception e) {
                    logger.error("电池条码解析错误", e);
                }
            }

        }

        return batteryDetailDto;
    }

    @Override
    public List<DmsBattery> battery14() {
        return batteryDao.battery14();
    }

    @Override
    public MyBatteryDto myAllBattery(Pageable<MyBatteryQueryDto> pageable) {

        MyBatteryQueryDto query = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        Integer userId = query.getUserId();
        Integer batteryStatus = query.getBatteryStatus();
        EntityWrapper<DmsBattery> wrapper = new EntityWrapper<>();
        wrapper.orderBy("ctime",false);
        if(Objects.nonNull(userId)){
            wrapper.eq("user_id",userId);
        }
        if(Objects.nonNull(batteryStatus)){
            if(MyBatteryQueryDto.REPAIR.equals(batteryStatus)){
                wrapper.eq("status", BatteryStatus.OPERATOR.getCode());
            } else if (MyBatteryQueryDto.RECEIVE.equals(batteryStatus)){
                wrapper.eq("status", BatteryStatus.RETURN_FACTORY.getCode());
            }
        }

        //只查询utime>=2020-05-01的电池（申总提的）
        wrapper.ge("utime", "2020-05-01");
        Page<DmsBattery> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        MyBatteryDto myBatteryDto = new MyBatteryDto();
        myBatteryDto.setPage(page);
        // 总电池数
        int total = selectCount(new EntityWrapper<DmsBattery>()
                .eq("user_id", userId)
                .in("status", new Integer[]{BatteryStatus.OPERATOR.getCode(), BatteryStatus.RETURN_FACTORY.getCode()}));
        myBatteryDto.setTotal(total);

        //
        if(MyBatteryQueryDto.REPAIR.equals(batteryStatus)){
            Integer repair = page.getTotal();
            Integer receive = total - repair;
            myBatteryDto.setReceiveNumber(receive);
            myBatteryDto.setRepairNumber(repair);
        } else if (MyBatteryQueryDto.RECEIVE.equals(batteryStatus)){
            Integer receive = page.getTotal();
            Integer repair = total - receive;
            myBatteryDto.setReceiveNumber(receive);
            myBatteryDto.setRepairNumber(repair);
        }

        return myBatteryDto;
    }
}
