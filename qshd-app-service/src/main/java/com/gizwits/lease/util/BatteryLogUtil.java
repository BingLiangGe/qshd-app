package com.gizwits.lease.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsBatteryLog;
import com.gizwits.lease.enums.BatteryLogNode;
import com.gizwits.lease.user.service.UserService;
import com.qshd.util.kafka.QshdKafkaProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 电池生命周期帮助类
 */
@Component
public class BatteryLogUtil {

    private static final Logger logger = LoggerFactory.getLogger(BatteryLogUtil.class);

//    private static DmsBatteryLogService dmsBatteryLogService;

    @Autowired
    @Qualifier("dmsBatteryLogProducer")
    private QshdKafkaProducer dmsBatteryLogProducer;

    @Autowired
    @Qualifier("batteryGizwitsLogProducer")
    private QshdKafkaProducer batteryGizwitsLogProducer;

    @Autowired
    @Qualifier("dmsBatteryDeviceProducer")
    private QshdKafkaProducer dmsBatteryDeviceProducer;
    @Autowired
    @Qualifier("dmsBatteryDeviceLossLogProducer")
    private QshdKafkaProducer dmsBatteryDeviceLossLogProducer;

    private static UserService userService;

    @Autowired
    public void setUserService(UserService userService) {
        BatteryLogUtil.userService = userService;
    }

    public boolean createBatteryLog(Integer type, Map<String,Object> map){
        logger.info("开始生产kafka数据 记录类型:type:"+type+"记录barCode:"+map.get("barCode"));
        DmsBatteryLog dmsBatteryLog = null;
        switch (type){
            case 1: // 首次入库
                createDmsBatteryLog(type,map);
                break;
            case 2: // 总仓入库
                createDmsBatteryLog(type,map);
                break;
            case 3: // 调拨分仓
                createDmsBatteryLog(type,map);
                break;
            case 4: // 分仓入库
                createDmsBatteryLog(type,map);
                break;
            case 5: // 调拨运营
                createDmsBatteryLog(type,map);
                break;
            case 6: // BD领用
                createDmsBatteryLog(type,map);
                break;
            case 7: // 投放
                createDBDmsBatteryLog(type,map);
                break;
            case 8: // 电池打卡上报(占时不记录)
                break;
            case 9: // 柜子打卡上报
                createCabinetDmsBatteryLog(type,map);
                break;
            case 10: // 占用
                createOccupyDmsBatteryLog(type,map);
                break;
            case 11: // 丢失
                dmsBatteryLog = new DmsBatteryLog();
                dmsBatteryLog.setType(type);
                dmsBatteryLog.setNode(BatteryLogNode.LOSE.getCode());
                dmsBatteryLog.setCtime(new Date());
                dmsBatteryLog.setBarCode(map.get("barCode").toString());
                dmsBatteryLog.setUserName(map.get("user_name").toString());

                try {
                    dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
                } catch (Exception e) {
                    logger.error("丢失kafka异常：{}",e);
                }
                break;
            case 12: // 注销
                dmsBatteryLog = new DmsBatteryLog();
                dmsBatteryLog.setType(type);
                dmsBatteryLog.setNode(BatteryLogNode.CANCELLATION.getCode());
                dmsBatteryLog.setCtime(new Date());
                dmsBatteryLog.setBarCode(map.get("barCode").toString());
                dmsBatteryLog.setUserName(map.get("user_name").toString());
                try {
                    dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
                } catch (Exception e) {
                    logger.error("注销kafka异常：{}",e);
                }
                break;
            case 13: // 恢复
                dmsBatteryLog = new DmsBatteryLog();
                dmsBatteryLog.setType(type);
                dmsBatteryLog.setNode(BatteryLogNode.RECOVERY.getCode());
                dmsBatteryLog.setCtime(new Date());
                dmsBatteryLog.setBarCode(map.get("barCode").toString());
                dmsBatteryLog.setUserName(map.get("user_name").toString());
                dmsBatteryLog.setUserId(Integer.valueOf(map.get("user_id").toString()));
                dmsBatteryLog.setOrderNo(map.get("order_no").toString());
                try {
                    dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
                } catch (Exception e) {
                    logger.error("恢复kafka异常：{}",e);
                }
                break;
            case 14: // 回收
                createDmsBatteryLog(type,map);
                break;
            case 15: // 退货
                createDmsBatteryLog(type,map);
                break;
            case 16: // 返厂
                createDmsBatteryLog(type,map);
                break;
            case 17: // 归还电池
                createCabinetDmsBatteryLog(type,map);
                break;
            case 18: // 借出电池
                createCabinetDmsBatteryLog(type,map);
                break;
            case 19: //调拨总仓
                createDmsBatteryLog(type,map);
                break;
        }

//        dmsBatteryLog.setCtime(new Date());

        return false;
    }


    /**
     * 仓库流转电池日志
     * @param type
     * @param map
     */
    public void createDmsBatteryLog(Integer type,Map<String,Object> map){
        String userName,depotName,barCode,supplierName = null;
        String collect = null;
        String batch = null;
        Integer node,userId,depotId = 0;
        DmsBatteryLog dmsBatteryLog = new DmsBatteryLog();
        dmsBatteryLog.setType(type);
        dmsBatteryLog.setCtime(new Date());
        userName = map.get("userName").toString(); //操作人
        userId = Integer.valueOf(map.get("userId").toString()); // 操作人id
        node = Integer.valueOf(map.get("node").toString());  //节点名称
        if(Objects.nonNull(map.get("depotName"))){
            depotName = map.get("depotName").toString(); //仓库名称
            dmsBatteryLog.setDepotName(depotName);
        }
        if(Objects.nonNull(map.get("depotId"))){
            depotId = Integer.valueOf(map.get("depotId").toString()); //仓库id
            dmsBatteryLog.setDepotId(depotId);
        }
        if(Objects.nonNull(map.get("supplierName"))){
            supplierName = map.get("supplierName").toString();

        }
        if(Objects.nonNull(map.get("collect"))){
            collect = map.get("collect").toString();
        }
        barCode = map.get("barCode").toString(); // 电池条码
        if(Objects.nonNull(map.get("batch"))){
            batch = map.get("batch").toString();    //批次
        }
        dmsBatteryLog.setUserName(userName);
        dmsBatteryLog.setUserId(userId);
        dmsBatteryLog.setBarCode(barCode);
        dmsBatteryLog.setNode(node);
        dmsBatteryLog.setBatch(batch);
        dmsBatteryLog.setSupplierName(supplierName);
        dmsBatteryLog.setCollect(collect);
//        dmsBatteryLogService.insert(dmsBatteryLog);

        try {
            dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
        } catch (Exception e) {
            logger.error("流转kafka异常：{}",e);
        }

    }

    /**
     * DB领用与放入电池
     * @param type
     * @param map
     */
    public void createDBDmsBatteryLog(Integer type,Map<String,Object> map){
        String userName,barCode,cabinetSno = null;
        Integer node,userId,door = 0;
        DmsBatteryLog dmsBatteryLog = new DmsBatteryLog();
        dmsBatteryLog.setType(type);
        dmsBatteryLog.setCtime(new Date());
        userName = map.get("userName").toString(); //操作人
        userId = Integer.valueOf(map.get("userId").toString()); // 操作人id
        node = Integer.valueOf(map.get("node").toString());  //节点名称
        barCode = map.get("barCode").toString(); // 电池条码
        cabinetSno =map.get("cabinet_sno").toString(); //柜子sno
        door = Integer.valueOf(map.get("door").toString()); //仓门号
        dmsBatteryLog.setUserName(userName);
        dmsBatteryLog.setUserId(userId);
        dmsBatteryLog.setBarCode(barCode);
        dmsBatteryLog.setNode(node);
        dmsBatteryLog.setCabinetSno(cabinetSno);
        dmsBatteryLog.setDoorNumber(door);
//        dmsBatteryLogService.insert(dmsBatteryLog);

        try {
            dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
        } catch (Exception e) {
            logger.error("kafka异常：{}",e);
        }
    }

    /**
     * 柜子上报电池信息
     * @param type
     * @param map
     */
    public void createCabinetDmsBatteryLog(Integer type,Map<String,Object> map){
        String cabinetSno,cabinetName,barCode,userName = null;
        String orderNo = null;
        Integer doorNumber,node,userId = null;
        cabinetSno = map.get("cabinet_sno").toString();
        cabinetName = map.get("cabinetName").toString();
        doorNumber = Integer.valueOf(map.get("doorNumber").toString());
        node = Integer.valueOf(map.get("node").toString());
        barCode = map.get("barCode").toString();
        if(Objects.nonNull(map.get("user_id"))){
            userId = Integer.valueOf(map.get("user_id").toString());
            userName = userService.selectById(userId).getNickname();
        }
        if(Objects.nonNull(map.get("order_no"))){
            orderNo = map.get("order_no").toString();
        }
        DmsBatteryLog dmsBatteryLog = new DmsBatteryLog();
        dmsBatteryLog.setCabinetSno(cabinetSno);
        dmsBatteryLog.setCabinetName(cabinetName);
        dmsBatteryLog.setDoorNumber(doorNumber);
        dmsBatteryLog.setCtime(new Date());
        dmsBatteryLog.setNode(node);
        dmsBatteryLog.setBarCode(barCode);
        dmsBatteryLog.setType(type);
        dmsBatteryLog.setUserId(userId);
        dmsBatteryLog.setUserName(userName);
        dmsBatteryLog.setOrderNo(orderNo);
//        dmsBatteryLogService.insert(dmsBatteryLog);

        try {
            dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
        } catch (Exception e) {
            logger.error("kafka异常：{}",e);
        }
    }

    /**
     * 机智云电池上线日志上报，转发给铁塔
     * @param jsonObject
     */
    public void createBatteryGizwitsLog(JSONObject jsonObject){

        try {
            batteryGizwitsLogProducer.send(jsonObject.toJSONString());
        } catch (Exception e) {
            logger.error("机智云kafka异常：{}",e);
        }
    }
    /**
     * 创建dms电池疑似丢失记录
     * @param jsonObject
     */
    public void createDMSBatteryLossLog(JSONObject jsonObject){

        try {
            dmsBatteryDeviceLossLogProducer.send(jsonObject.toJSONString());
        } catch (Exception e) {
            logger.error("机智云kafka异常：{}",e);
        }
    }

    /**
     * dms数据上报，MongoDB存储
     * @param dmsBattery
     */
    public void createDMSBatteryInfo(DmsBattery dmsBattery){

        try {
            dmsBatteryDeviceProducer.send(JSONObject.toJSONString(dmsBattery));
        } catch (Exception e) {
            logger.error("机智云kafka异常：{}",e);
        }
    }

    /**
     * 电池占用
     * @param type
     * @param map
     */
    public void createOccupyDmsBatteryLog(Integer type,Map<String,Object> map){
        String barCode = null,orderNo = null;
        Integer node,occupy = 0;
        if(Objects.nonNull(map.get("barCode"))){
            barCode = map.get("barCode").toString();
        }
        orderNo = map.get("orderNo").toString();
        node = Integer.valueOf(map.get("node").toString());
        occupy = Integer.valueOf(map.get("occupy").toString());
        DmsBatteryLog dmsBatteryLog = new DmsBatteryLog();
        dmsBatteryLog.setBarCode(barCode);
        dmsBatteryLog.setOrderNo(orderNo);
        dmsBatteryLog.setCtime(new Date());
        dmsBatteryLog.setNode(node);
        dmsBatteryLog.setOccupy(occupy);
        dmsBatteryLog.setType(type);
//        dmsBatteryLogService.insert(dmsBatteryLog);

        try {
            dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
        } catch (Exception e) {
            logger.error("kafka异常：{}",e);
        }
    }

    public void createTest(){
        DmsBatteryLog dmsBatteryLog = new DmsBatteryLog();
        dmsBatteryLog.setId(0);
        dmsBatteryLog.setCtime(new Date());
        dmsBatteryLog.setNode(1);
        dmsBatteryLog.setOccupy(1);
        dmsBatteryLog.setType(1);
        try {
            dmsBatteryLogProducer.send(JSON.toJSONString(dmsBatteryLog));
        } catch (Exception e) {
            logger.error("kafka异常：{}",e);
        }
    }

}
