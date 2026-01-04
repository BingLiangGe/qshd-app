package com.gizwits.lease.cabinet2warning.service.impl;

import cn.jiguang.common.utils.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.PushToDingDingService;
import com.gizwits.lease.cabinet.enums.CabinetWarningType;
import com.gizwits.lease.cabinet2warning.dao.Cabinet2WarningDao;
import com.gizwits.lease.cabinet2warning.dto.*;
import com.gizwits.lease.cabinet2warning.entity.Cabinet2Warning;
import com.gizwits.lease.cabinet2warning.service.Cabinet2WarningService;
import com.gizwits.lease.common.aliyun.AliyunPhoneCallNoticeResponse;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.enums.WarningMsgStatusEnums;
import com.gizwits.lease.dms.enums.WarningParameterEnums;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.qshd.wx.service.SendWxMsgService;
import com.gizwits.lease.warning.dao.WarningPhoneCallNoticeConfigDao;
import com.gizwits.lease.warning.dao.WarningPhoneCallNoticeRecordDao;
import com.gizwits.lease.warning.dto.WarningEarlyBatteryMsgdto;
import com.gizwits.lease.warning.dto.WarningPhoneCallNoticeConfigDto;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.gizwits.lease.warning.entity.WarningEarlyInfo;
import com.gizwits.lease.warning.entity.WarningPhoneCallNoticeRecord;
import com.gizwits.lease.warning.service.WarningEarlyConfigService;
import com.gizwits.lease.warning.service.WarningEarlyInfoService;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 2.0 柜子预警 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-05-23
 */
@Service
public class Cabinet2WarningServiceImpl extends ServiceImpl<Cabinet2WarningDao, Cabinet2Warning> implements Cabinet2WarningService {

    Logger logger = LoggerFactory.getLogger (Cabinet2WarningServiceImpl.class);

    @Autowired
    DeviceService deviceService;

    @Autowired
    BoliweiCtrlService boliweiCtrlService;

    @Autowired
    PushToDingDingService pushDDCabinetWarning;

    @Autowired
    WarningEarlyConfigService warningEarlyConfigService;

    @Autowired
    IDmsUserBindCabinetService userBindCabinetService;

    @Autowired
    DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    IDmsUserService dmsUserService;

    @Autowired
    WarningEarlyInfoService warningEarlyInfoService;

    @Autowired
    SendWxMsgService sendWxMsgService;

    @Autowired
    private WarningPhoneCallNoticeConfigDao warningPhoneCallNoticeConfigDao;

    @Autowired
    private WarningPhoneCallNoticeRecordDao warningPhoneCallNoticeRecordDao;

    @Autowired
    private OrderBaseService orderBaseService;


    /**
     * 保存预警消息到数据库并且推送相关预警得信息到钉钉群
     * @param cabinetWarningDto
     * @return
     */
    @Override
    public boolean saveCabinetWaningReport(CabinetWarningDto cabinetWarningDto) {
        if (StringUtils.isEmpty (cabinetWarningDto.getCabinet_mac () )){
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERROR);
        }
        logger.info("###saveCabinetWaningReport 预警上报--> 预警信息 = {}", JSONObject.toJSONString(cabinetWarningDto));
        Device device = deviceService.getDeviceByMac (cabinetWarningDto.getCabinet_mac ());
        if (Objects.isNull ( device)){
            LeaseException.throwSystemException (LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
        }

        if(device.getName().startsWith("工厂初次上线")){
            logger.info("###saveCabinetWaningReport 预警上报-->  设备为初次上线的  不进行预警 msc={}, 预警信息 = {}",
                    device.getMac(), JSONObject.toJSONString(cabinetWarningDto));
            return true;
        }

        Date nowDate = new Date ();
        Cabinet2Warning cabinet2Warning = new Cabinet2Warning ();
        cabinet2Warning.setCtime (nowDate);
        cabinet2Warning.setCabinetMac (cabinetWarningDto.getCabinet_mac ());
        cabinet2Warning.setWarningType (cabinetWarningDto.getWarning_type ());
        cabinet2Warning.setWarningValue (cabinetWarningDto.getWarning_value ());
        boolean result=  insert (cabinet2Warning);

        if (result){

            //上报的预警值列表
            List<Double> reportWarningValueList = new ArrayList<>();

            /** 语音电话预警标题 */
            String callPhoneWarningTitle = null;

            //电池条码
            String batterySno = "--";
            String doorNo = "";

            /**
             *   check_error_CELL_TEMP:电池温度
             *   check_error_CELL_VOLTAGE_DIFF压差
             *   backup_battery_voltage_fire_pump消防泵备用电池电压
             *   backup_battery_voltage_industrial_control_panel工控板备用电池电压
             *   water_tanks消防水箱(0无水1有水)
             *   smoke_enable烟感触发(0未触发1触发)
             */
            String parameter="";
            String warningTypeDesc = "无";
            String reportWarningValueStr = cabinetWarningDto.getWarning_value ();
            if (Objects.isNull (CabinetWarningType.get (cabinetWarningDto.getWarning_type ()))){
                logger.error ("无此预警类型定义，柜子误报");
                warningTypeDesc = "无此预警类型定义，柜子误报";
            }else{
                switch (CabinetWarningType.get (cabinetWarningDto.getWarning_type ())){
                    case SMOKE_ENABLE:
                        /**  烟感警告 TODO 事故 级别 */
                        callPhoneWarningTitle = "烟感警报";
                        parameter = WarningParameterEnums.SMOKE_ENABLE.getCode();

                        reportWarningValueList.add(Double.parseDouble(reportWarningValueStr));

                        warningTypeDesc= SmokeWarningValue.get (Integer.valueOf (reportWarningValueStr)).getDesc ();
                        break;

                    case WAREHOUSE_TEMP:
                        /**  单仓温度警告 */
                        callPhoneWarningTitle = "单元仓温度过高";
                        parameter = WarningParameterEnums.WAREHOUSE_TEMP.getCode();

                        TemperatureWarningValueDto temperatureWarningValueDto = JSONObject.parseObject(reportWarningValueStr,TemperatureWarningValueDto.class);

                        doorNo = String.valueOf(temperatureWarningValueDto.getDoor_no ());

                        warningTypeDesc= "当前温度值:"+temperatureWarningValueDto.getValue ();

                        //取温度值
                        reportWarningValueList.add(temperatureWarningValueDto.getValue());

                        break;

                    case EXTERNAL_POWER_OUTAGE:
                        /** 外部断电警告 */
                        callPhoneWarningTitle = "外部断电";
                        parameter = WarningParameterEnums.EXTERNAL_POWER_OUTAGE.getCode();
                        reportWarningValueList.add(Double.parseDouble(reportWarningValueStr));
                        warningTypeDesc = "断电类型：" + ExternalPowerOutageWarningValue.get (Integer.valueOf (reportWarningValueStr)).getDesc ();
                        break;

                    case WATER_TANKS:
                        /** 水箱警告 */
                        callPhoneWarningTitle = "消防水箱";
                        parameter = WarningParameterEnums.WATER_TANKS.getCode();
                        reportWarningValueList.add(Double.parseDouble(reportWarningValueStr));
                        warningTypeDesc= "水箱状态："+WaterTankWarningValue.get (Integer.valueOf (cabinetWarningDto.getWarning_value())).getDesc ();
                        break;

                    case PUMP_WARNING:
                        /** 水泵警告 */
                        callPhoneWarningTitle = "消防水泵";
                        parameter = WarningParameterEnums.PUMP_WARNING.getCode();
                        reportWarningValueList.add(Double.parseDouble(reportWarningValueStr));
                        warningTypeDesc= "水泵状态："+PumpWarningValue.get (Integer.valueOf (cabinetWarningDto.getWarning_value())).getDesc ();
                        break;

                    case BACKUP_BATTERY_VOLTAGE_FIRE_PUMP:
                        /** 消防泵备用电池电压 */
                        parameter = WarningParameterEnums.BACKUP_BATTERY_VOLTAGE_FIRE_PUMP.getCode();
                        reportWarningValueList.add(Double.parseDouble(reportWarningValueStr));
                        warningTypeDesc = "电池电压（毫伏）："+cabinetWarningDto.getWarning_value();
                        break;

                    case FRONT_DOOR:
                        /** 前门开关状态警告 */
                        callPhoneWarningTitle = "前门开关状态";
                        parameter = WarningParameterEnums.FRONT_DOOR.getCode();
                        reportWarningValueList.add(Double.parseDouble(reportWarningValueStr));
                        warningTypeDesc= "前门状态：" + FrontDoorWarningValue.get (Integer.valueOf (cabinetWarningDto.getWarning_value())).getDesc ();
                        break;

                    case CHARGING_STATUS_ABNORMAL:
                        /** 充电状态异常警告 */
                        callPhoneWarningTitle = "充电状态异常";
                        parameter = WarningParameterEnums.CHARGING_STATUS_ABNORMAL.getCode();

                        ChargingStatusAbnormalDto chargingStatusAbnormalDto =
                                JSONObject.parseObject(reportWarningValueStr,ChargingStatusAbnormalDto.class);

                        doorNo = String.valueOf(chargingStatusAbnormalDto.getDoor_no ());

                        warningTypeDesc = "充电状态描述："+ChargingStatusAbnormalWarningValue.get (chargingStatusAbnormalDto.getStatus ().intValue()).getDesc ();

                        reportWarningValueList.add(chargingStatusAbnormalDto.getStatus ());
                        break;

                    case CABINET_MAIN_BOARD_BATTERY_STANDBY:
                        /** 消防工控板备用电池电压小于预警值 TODO 高风险 级别*/
                        callPhoneWarningTitle = "消防工控板备用电池电压";
                        parameter = WarningParameterEnums.CABINET_MAIN_BOARD_BATTERY_STANDBY.getCode();

                        CabinetMainBoardBatteryStandbyDto cabinetMainBoardBatteryStandbyDto =
                                JSONObject.parseObject(reportWarningValueStr,CabinetMainBoardBatteryStandbyDto.class);

                        //取毫伏电压
                        reportWarningValueList.add(cabinetMainBoardBatteryStandbyDto.getCabinet_main_board_battery_standby());

                        warningTypeDesc = "电池电压（毫伏）："+cabinetMainBoardBatteryStandbyDto.getCabinet_main_board_battery_standby();
                        break;

                    case PUMP_BATTERY_VOLUME_STANDBY:
                        /** 抽水泵电池电压小于预警值 TODO 高风险 级别*/
                        callPhoneWarningTitle = "抽水泵电池电压";
                        parameter = WarningParameterEnums.PUMP_BATTERY_VOLUME_STANDBY.getCode();

                        PumpBatteryVolumeStandbyDto pumpBatteryVolumeStandbyDto =
                                JSONObject.parseObject(reportWarningValueStr,PumpBatteryVolumeStandbyDto.class);

                        //取毫伏电压
                        reportWarningValueList.add(pumpBatteryVolumeStandbyDto.getPump_battery_volume_standby());

                        warningTypeDesc = "电池电压（毫伏）："+pumpBatteryVolumeStandbyDto.getPump_battery_volume_standby();
                        break;

                    case BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP:
                        /** 电芯最高温度、最低温度都大于预警值 TODO 事故 级别 */
                        callPhoneWarningTitle = "电池温度过高";
                        parameter = WarningParameterEnums.BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP.getCode();

                        CoreTemperatureWarningDto coreTemperatureWarningDto =
                                JSONObject.parseObject(reportWarningValueStr, CoreTemperatureWarningDto.class);

                        batterySno = coreTemperatureWarningDto.getBattery_sno();
                        doorNo = String.valueOf(coreTemperatureWarningDto.getDoor_id());

                        warningTypeDesc =
                                "电芯最高温度（T1）：" + coreTemperatureWarningDto.getBattery_cell_highest_temp() + "， "+
                                "电芯最低温度（T2）：" + coreTemperatureWarningDto.getBattery_cell_lowest_temp();

                        //T1温度
                        reportWarningValueList.add(coreTemperatureWarningDto.getBattery_cell_highest_temp());
                        //T2温度
                        reportWarningValueList.add(coreTemperatureWarningDto.getBattery_cell_lowest_temp());

                        break;

                    case BATTERY_CELL_HIGHEST_TEMP:
                        /** 电芯最高温度持续五分钟都大于预警值 TODO 事故 级别 */
                        callPhoneWarningTitle = "电池温度持续过高";
                        parameter = WarningParameterEnums.BATTERY_CELL_HIGHEST_TEMP.getCode();

                        CoreTemperatureContinuedWarningDto coreTemperatureContinuedWarningDto =
                                JSONObject.parseObject(reportWarningValueStr, CoreTemperatureContinuedWarningDto.class);

                        batterySno = coreTemperatureContinuedWarningDto.getBattery_sno();
                        doorNo = String.valueOf(coreTemperatureContinuedWarningDto.getDoor_id());

                        warningTypeDesc =
                                "电芯最高温度：" + coreTemperatureContinuedWarningDto.getBattery_cell_highest_temp() + "， "+
                                "持续高温时间（分钟）：" + coreTemperatureContinuedWarningDto.getConstant_high_temp_larger_than_65_time();

                        //持续时间
                        reportWarningValueList.add(coreTemperatureContinuedWarningDto.getConstant_high_temp_larger_than_65_time());
                        //温度
                        reportWarningValueList.add(coreTemperatureContinuedWarningDto.getBattery_cell_highest_temp());

                        break;

                    case BIGGEST_VOLUME_PRESSURE_DIFF_AND_BIGGEST_VOLUME_VALUE:
                        /** 最大电池压差大于预警值，并且最大电池电压大于4.25v小于4.3v TODO 高风险 级别 */
                        callPhoneWarningTitle = "最大电池压差、最大电池电压";
                        parameter = WarningParameterEnums.BIGGEST_VOLUME_PRESSURE_DIFF_AND_BIGGEST_VOLUME_VALUE.getCode();

                        BiggestVolumePressureDiffDto biggestVolumePressureDiffDto =
                                JSONObject.parseObject(reportWarningValueStr, BiggestVolumePressureDiffDto.class);

                        batterySno = biggestVolumePressureDiffDto.getBattery_sno();
                        doorNo = String.valueOf(biggestVolumePressureDiffDto.getDoor_id());

                        warningTypeDesc =
                                "最大电池压差(毫伏)：" + biggestVolumePressureDiffDto.getBiggest_volume_pressure_diff() + "， "+
                                "最大电池电压(毫伏)：" + biggestVolumePressureDiffDto.getBiggest_volume_value();

                        //压差
                        reportWarningValueList.add(biggestVolumePressureDiffDto.getBiggest_volume_pressure_diff());
                        //电压
                        reportWarningValueList.add(biggestVolumePressureDiffDto.getBiggest_volume_value());

                        break;

                    case BIGGEST_VOLUME_PRESSURE_DIFF:
                        /** 最大电池压差大于预警值 TODO 高风险 级别 */
                        callPhoneWarningTitle = "最大电池压差";
                        parameter = WarningParameterEnums.BIGGEST_VOLUME_PRESSURE_DIFF.getCode();

                        BiggestVolumePressureDiffDto biggestVolumePressureDiffDto2 =
                                JSONObject.parseObject(reportWarningValueStr, BiggestVolumePressureDiffDto.class);

                        batterySno = biggestVolumePressureDiffDto2.getBattery_sno();
                        doorNo = String.valueOf(biggestVolumePressureDiffDto2.getDoor_id());

                        warningTypeDesc =
                                "最大电池压差(毫伏)：" + biggestVolumePressureDiffDto2.getBiggest_volume_pressure_diff();

                        //压差
                        reportWarningValueList.add(biggestVolumePressureDiffDto2.getBiggest_volume_pressure_diff());

                        break;

                    case SOC_SUDDEN_CHANGE_RATE:
                        /** 压降突变，大于预警百分比 TODO 高风险 级别 */
                        callPhoneWarningTitle = "压降突变";
                        parameter = WarningParameterEnums.SOC_SUDDEN_CHANGE_RATE.getCode();

                        SocSuddenChangeRateDto socSuddenChangeRateDto =
                                JSONObject.parseObject(reportWarningValueStr, SocSuddenChangeRateDto.class);

                        batterySno = socSuddenChangeRateDto.getBattery_sno();
                        doorNo = String.valueOf(socSuddenChangeRateDto.getDoor_id());

                        warningTypeDesc =
                                "压降突变值(百分比)：" + socSuddenChangeRateDto.getSoc_sudden_change_rate();

                        //压降突变值
                        reportWarningValueList.add(socSuddenChangeRateDto.getSoc_sudden_change_rate());

                        break;

                    case SOC_RATE_RISE:
                        /** 5分钟内SOC增长小于预警值，且连续3次 TODO 高风险 级别 */
                        callPhoneWarningTitle = "SOC增长";
                        parameter = WarningParameterEnums.SOC_RATE_RISE.getCode();

                        SocRateRiseDto socRateRiseDto =
                                JSONObject.parseObject(reportWarningValueStr, SocRateRiseDto.class);

                        batterySno = socRateRiseDto.getBattery_sno();
                        doorNo = String.valueOf(socRateRiseDto.getDoor_id());

                        warningTypeDesc =
                                "SOC5分钟内增长斜率（百分比）：" + socRateRiseDto.getSoc_rate_rise()+"， "+
                                "连续监测次数：" + socRateRiseDto.getConstant_times();

                        //SOC5分钟内增长斜率
                        reportWarningValueList.add(socRateRiseDto.getSoc_rate_rise());
                        //次数
                        reportWarningValueList.add(socRateRiseDto.getConstant_times());

                        break;
                }
            }


            if (StringUtils.isNotEmpty (warningTypeDesc)){
                String warnngType = "警告类型:";
                if (Objects.nonNull (CabinetWarningType.get (cabinetWarningDto.getWarning_type ()))){
                    warnngType =warnngType+ CabinetWarningType.get (cabinetWarningDto.getWarning_type ( )).getDesc ();
                }
                SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                String currentTime = simpleFormat.format (new Date ());
                String warnngTypeValue ="站点:"+device.getName ()+"  \n"
                        +"时间:"+currentTime+"  \n"
                        + warnngType+"  \n"
                        + "警告信息:"+warningTypeDesc;

                String targetUsers = SysConfigUtils.get(CommonSystemConfig.class).getNoticeCabinet2WarningUserList();
                sendWxMsgService.sendWxNoticeByUser (targetUsers,warnngTypeValue);
            }

            if (StringUtils.isEmpty (parameter)){
                return false;
            }

            //根据预警参数 获取到相关预警信息[ 且比较 上报值 与 配置值 是否匹配 ]
            WarningEarlyConfig warningConfig = this.getWarningEarlyConfigAndCompare(parameter, reportWarningValueList, cabinetWarningDto.getCabinet_mac());

            if (Objects.nonNull (warningConfig)){
                WarningEarlyInfo warningEarlyInfo = new WarningEarlyInfo ();
                warningEarlyInfo.setWarningName(warningConfig.getWarningName());//预警名称
                warningEarlyInfo.setWarningId(warningConfig.getId());//预警ID
                warningEarlyInfo.setCtime(nowDate);//预警上报的时间，以记录时间为准
                warningEarlyInfo.setUtime(nowDate);
                warningEarlyInfo.setParameter(warningConfig.getParameter());//参数名称

                /* 弃用
                warningEarlyInfo.setReportNumber(warningValue);//预警上报数值
                warningEarlyInfo.setWarningNumber(warningConfig.getNumber());//预警阈值
                */
                warningEarlyInfo.setReportValue(reportWarningValueList.toString());//预警上报数值
                warningEarlyInfo.setWarningValue(warningConfig.getValue());//预警阈值组

                warningEarlyInfo.setWarningType(warningConfig.getType ());//告警类型  1 硬件  2软件
                warningEarlyInfo.setLevel(warningConfig.getLevel());//告警级别
                warningEarlyInfo.setSn(batterySno);//设置电池条码


                //柜子电池预警 设置订单号、并且获取电池绑定的额责任人
                if(StringUtils.isNotEmpty(batterySno) && !"--".equals(batterySno)){
                    //3、查找电池最新状态，有无使用中的订单，没有则查询dms_battery
                    EntityWrapper<OrderBase> orderBaseEntityWrapper = new EntityWrapper<>();
                    orderBaseEntityWrapper.eq("bar_sn", batterySno).eq("order_status", OrderStatus.USING.getCode());
                    OrderBase usingOrder = orderBaseService.selectOne(orderBaseEntityWrapper);
                    if(usingOrder!=null){
                        //4、查找责任人，优先查电池绑定人，再查柜子
                        WarningEarlyBatteryMsgdto batteryMsgdto = new WarningEarlyBatteryMsgdto();
                        batteryMsgdto.setSn(batterySno);
                        warningEarlyInfo = warningEarlyInfoService.getCabinetResponsible(batteryMsgdto, usingOrder, warningEarlyInfo);

                        if(warningEarlyInfo==null){
                            logger.error("###saveCabinetWaningReport 预警时、查询电池订单或者电池信息失败  预警不成功");
                            return false;
                        }
                    }
                }
                if(StringUtils.isEmpty(warningEarlyInfo.getCabinetName())){
                    warningEarlyInfo.setCabinetName (device.getName ());//站点名称
                }
                if(StringUtils.isEmpty(warningEarlyInfo.getCabinetIdx())){
                    warningEarlyInfo.setCabinetIdx(doorNo);//仓门编号
                }
                if(StringUtils.isEmpty(warningEarlyInfo.getCabinetMac())){
                    warningEarlyInfo.setCabinetMac(device.getMac ());//柜子mac
                }
                if(StringUtils.isEmpty(warningEarlyInfo.getOrderNo())){
                    warningEarlyInfo.setOrderNo("--");
                }
                if(StringUtils.isEmpty(warningEarlyInfo.getProvince())){
                    warningEarlyInfo.setProvince (device.getProvince ());
                }
                if(StringUtils.isEmpty(warningEarlyInfo.getCity())){
                    warningEarlyInfo.setCity (device.getCity ());
                }

                DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById (device.getLaunchAreaId ());
                warningEarlyInfo.setAddress(deviceLaunchArea.getAddress ());

                if(StringUtils.isEmpty(warningEarlyInfo.getCabinetResponsible())){
                    //获取站点负责人信息
                    EntityWrapper<DmsUserBindCabinet> userBindCabinetEntityWrapper = new EntityWrapper<>();
                    userBindCabinetEntityWrapper.eq("cabinet_mac", device.getMac ())
                            .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode ());
                    DmsUserBindCabinet userBindCabinet = userBindCabinetService.selectOne(userBindCabinetEntityWrapper);
                    if (Objects.nonNull (userBindCabinet)){
                        DmsUser dmsUser = dmsUserService.selectById (userBindCabinet.getUserId ());
                        if (Objects.nonNull (dmsUser)){
                            warningEarlyInfo.setCabinetResponsible(dmsUser.getUsername ()); //站点负责人
                            warningEarlyInfo.setCabinetResponsibleMobile(dmsUser.getMobile());
                            warningEarlyInfo.setDmsUserId(dmsUser.getId());
                        }
                    }
                }

                warningEarlyInfo.setInformUser(warningConfig.getInformUser());//额外通知人
                warningEarlyInfo.setInformUserMobile(warningConfig.getInformUserMobile());//额外通知人手机号
                warningEarlyInfo.setMsgForm(warningConfig.getMsgForm());//消息通知方式 0 全部  1  短信   2 钉钉

                warningEarlyInfo.setMsgStatus(WarningMsgStatusEnums.PROCESSING_WAIT.getCode ());//消息处理状态
                warningEarlyInfo.setCauses(warningTypeDesc);

                boolean call = Boolean.FALSE;//是否拨打电话
                String msgResult = "";
                if (Objects.nonNull(warningConfig.getMsgForm())) {
                    warningEarlyInfo.setIsMsg(1);
                    String[] msgForm = warningConfig.getMsgForm().split(",");
                    for (String form : msgForm) {// 1  短信   2 钉钉  3 电话
                        if (form.equals("1")) {
                            msgResult += warningEarlyInfoService.sendToMobile(warningConfig.getInformUserMobile(), warningEarlyInfo);
                        } else if (form.equals("2")) {
                            if(StringUtils.isNotEmpty(msgResult)){
                                msgResult += " , ";
                            }
                            msgResult += warningEarlyInfoService.sendToDingTalk(warningEarlyInfo, warningConfig, parameter);

                        } else if(form.equals("3")){
                            call = Boolean.TRUE;
                        }
                    }
                }

                warningEarlyInfo.setMsgResult(msgResult);
                if (Objects.nonNull(msgResult)) {
                    warningEarlyInfo.setMsgTime(nowDate);//填充消息通知时间
                }
                //新增预警记录
                warningEarlyInfoService.insert(warningEarlyInfo);

                /** 拨打电话 */
                if(call){
                    //获取 电话预警人员名单
                    List<WarningPhoneCallNoticeConfigDto> phoneCallNoticeList = warningPhoneCallNoticeConfigDao.queryListByCity(device.getCity());
                    if(!CollectionUtils.isEmpty(phoneCallNoticeList)){
                        WarningPhoneCallNoticeRecord callNoticeRecord = null;
                        for (WarningPhoneCallNoticeConfigDto phoneDto : phoneCallNoticeList){
                            try {
                                callNoticeRecord = new WarningPhoneCallNoticeRecord();
                                //拨打语音电话To阿里云
                                AliyunPhoneCallNoticeResponse callResponse = warningEarlyInfoService.callPhoneToAliyun(warningEarlyInfo,
                                        phoneDto.getMobileNo(), callPhoneWarningTitle);
                                //复制请求and响应数据
                                BeanUtils.copyProperties(callResponse, callNoticeRecord);
                                //设置其它数据
                                callNoticeRecord.setWarningInfoId(warningEarlyInfo.getId());
                                callNoticeRecord.setCtime(new Date());
                                callNoticeRecord.setUtime(callNoticeRecord.getCtime());
                                //执行 预警电话通知记录 插入
                                warningPhoneCallNoticeRecordDao.insert(callNoticeRecord);
                            } catch (Exception e) {
                                logger.error("###saveCabinetWaningReport 事故级别--拨打语音电话To阿里云--异常  电话 = " +
                                        phoneDto.getMobileNo() + ", 预警信息记录ID = " + warningEarlyInfo.getId(),e);
                            }
                        }
                    }
                }

                //修改预警配置中的预警数量
                warningEarlyInfoService.updateByWarningCount(warningEarlyInfo.getWarningId());

                logger.info("###saveCabinetWaningReport 预警成功发送");
            }else{
                logger.info("###saveCabinetWaningReport 预警不成功、未配置or条件不满足");
            }
        }
        return result;
    }




    /**
     * 根据预警参数 获取到相关预警信息[ 且比较 上报值 与 配置值 是否匹配 ]
     * 
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/9 14:06
     * @Param [parameter, reportWarningValueList, reportCabinetMac]
     * @return com.gizwits.lease.warning.entity.WarningEarlyConfig
     **/
    private WarningEarlyConfig getWarningEarlyConfigAndCompare(String parameter, List<Double> reportWarningValueList,
                                                               String reportCabinetMac) {
        logger.info("###getWarningEarlyConfigAndCompare  根据预警参数 获取到相关预警信息[ 且比较 上报值 与 配置值 是否匹配 ]  " +
                "入参  parameter = {}, reportWarningValueList = {}, reportCabinetMac = {}",
                parameter, JSONObject.toJSONString(reportWarningValueList), reportCabinetMac);

        if (StringUtils.isEmpty(parameter) || CollectionUtils.isEmpty(reportWarningValueList)) {
            logger.error("###getWarningEarlyConfigAndCompare  根据预警参数 获取到相关预警信息 参数 或者 上报预警值 为空");
            return null;
        }

        //根据预警参数 获取 最后更新的一条 预警配置
        EntityWrapper<WarningEarlyConfig> warningEarlyConfigEntityWrapper = new EntityWrapper<>();
        warningEarlyConfigEntityWrapper.eq("parameter", parameter)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("utime", false)//根据更新时间降序
                .last("limit 1");
        WarningEarlyConfig warningEarlyConfig = warningEarlyConfigService.selectOne(warningEarlyConfigEntityWrapper);
        if (warningEarlyConfig == null) {
            logger.error("###getWarningEarlyConfigAndCompare  根据预警参数 未获取到相关预警信息   parameter = {}", parameter);
            return null;
        }

        //配置的预警阀值条件组
        String configWarningValueStr = warningEarlyConfig.getValue();

        if (StringUtils.isEmpty(configWarningValueStr)) {
            logger.error("###getWarningEarlyConfigAndCompare  根据预警参数 获取到相关预警信息 未配置阀值组信息  " +
                    " parameter = {}", parameter);
            return null;
        }

        //比较 上报预警值 与 配置阀值 是否匹配
        boolean compareResult = this.compareWarningValue(reportWarningValueList, configWarningValueStr);

        if (compareResult) {
            //需查找  0：未处理 and 1：处理中 的 预警信息
            Integer msgStatus[] = new Integer[]{WarningMsgStatusEnums.PROCESSING_WAIT.getCode(),
                    WarningMsgStatusEnums.PROCESSING_IN.getCode()};

            EntityWrapper<WarningEarlyInfo> warningEarlyInfoEntityWrapper = new EntityWrapper<>();
            warningEarlyInfoEntityWrapper.eq("parameter", parameter)
                    .eq("warning_id", warningEarlyConfig.getId())
                    .eq("cabinet_mac", reportCabinetMac)
                    .in("msg_status", msgStatus)
                    //.gt ("warning_number",warningEarlyConfig.getNumber ())
                    .last("limit 1");

            WarningEarlyInfo originWarningInfo = warningEarlyInfoService.selectOne(warningEarlyInfoEntityWrapper);
            //如果 该机器同一个预警 存在 未处理 and 处理中 的预警信息则直接跳出预警，且后续不再执行预警通知动作
            if (originWarningInfo != null) {
                logger.info("###getWarningEarlyConfigAndCompare 预警上报-->当前预警还存在未处理或处理中的工单、" +
                        "跳出预警通知...存在的预警记录ID = {}", originWarningInfo.getId());
                warningEarlyConfig = null;//如果存在未处理或处理中的预警记录，则当前预警不做处理
            }
        }else{
            warningEarlyConfig = null;//上报值与预警值比较未通过
        }

        return warningEarlyConfig;
    }


    /**
     * 比较 上报预警值 与 配置阀值 是否匹配
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/9 13:44
     * @Param [reportWarningValueList 上报的预警数值列表, configWarningValueStr 配置的预警阀值条件组]
     * @return boolean
     **/
    private boolean compareWarningValue(List<Double> reportWarningValueList, String configWarningValueStr) {
        logger.info("###comparewarningValue  比较 上报预警值 与 配置阀值 是否匹配  入参  " +
                        "reportWarningValueList = {}, configWarningValueStr = {}",
                JSONObject.toJSONString(reportWarningValueList), configWarningValueStr);
        boolean result = Boolean.FALSE;
        try {
            //分割阀值条件组，如：【>,100,and;be,4250-4300,no;】分割成 【>,100,and】【be,4250-4300,no】
            String[] vauleArr = configWarningValueStr.split(";");
            //配置中的阀值条件组
            List<String> valueList = new ArrayList<>();
            for (String valueStr : vauleArr) {
                if (!StringUtils.isEmpty(valueStr)) {
                    valueList.add(valueStr);
                }
            }

            //TODO 上报预警值 与 配置中的条件组 数量大小必须一致
            if (reportWarningValueList.size() != valueList.size()) {
                logger.error("###comparewarningValue 比较 上报预警值 与 配置阀值 是否匹配  --> 上报预警值 与 配置中的条件组 数量大小不一致");
                return result;
            }

            //与下一个阀值条件的关系（and、or、no【no只能出现在最后】）
            String andOr = "";
            //上一个比对结果
            boolean lastResult = Boolean.TRUE;
            for (int i = 0; i < valueList.size(); i++) {
                //分割单条阀值条件，如：【>,100,and】分割成【>】【100】【and】
                String[] split = valueList.get(i).split(",");
                if (split != null && split.length == 3) {
                    //比较符
                    String compare = split[0];
                    //比较值
                    String compareValue = split[1];

                    //上报的预警值
                    double reportValue = reportWarningValueList.get(i).doubleValue();

                    //当前比对结果
                    boolean thisResult = Boolean.FALSE;

                    //根据比较规则进行判断
                    switch (compare) {
                        case "<":
                            if (reportValue < Double.parseDouble(compareValue)) {
                                thisResult = Boolean.TRUE;
                            } else {
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                //与上一条是属于 并且 的关系,即都为true
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                //与上一条属于 or ，或者当前为第一条、那就只需要判断当前结果即可
                                if (!result) {
                                    //当最终结果为false时才给当前结果
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        case "<=":
                            if (reportValue <= Double.parseDouble(compareValue)) {
                                thisResult = Boolean.TRUE;
                            } else {
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                if (!result) {
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        case ">":
                            if (reportValue > Double.parseDouble(compareValue)) {
                                thisResult = Boolean.TRUE;
                            } else {
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                if (!result) {
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        case ">=":
                            if (reportValue >= Double.parseDouble(compareValue)) {
                                thisResult = Boolean.TRUE;
                            } else {
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                if (!result) {
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        case "=":
                            if (reportValue == Double.parseDouble(compareValue)) {
                                thisResult = Boolean.TRUE;
                            } else {
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                if (!result) {
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        case "!=":
                            if (reportValue != Double.parseDouble(compareValue)) {
                                thisResult = Boolean.TRUE;
                            } else {
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                if (!result) {
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        case "be":
                            //be = 区间比较
                            String[] compareValueArr = compareValue.split("-");
                            if (compareValueArr.length == 2) {
                                double minNum = Double.parseDouble(compareValueArr[0]);
                                double maxNum = Double.parseDouble(compareValueArr[1]);
                                if (reportValue >= minNum && reportValue <= maxNum) {
                                    thisResult = Boolean.TRUE;
                                } else {
                                    thisResult = Boolean.FALSE;
                                }
                            } else {
                                logger.error("###comparewarningValue 比较 上报预警值 与 配置阀值 是否匹配  区间比较-配置值格式错误，必须是【minNum-maxNum】 compareValue = " + compareValue);
                                thisResult = Boolean.FALSE;
                            }

                            if ("and".equals(andOr)) {
                                result = (lastResult && thisResult) ? true : false;

                            } else {
                                if (!result) {
                                    result = thisResult;
                                }
                            }
                            lastResult = thisResult;

                            break;

                        default:
                            break;
                    }
                }else{
                    result = Boolean.FALSE;
                    logger.error("###comparewarningValue  配置的阀值表达式不正确 【"+configWarningValueStr+"】");
                }
                andOr = split[2];
            }
        } catch (Exception e) {
            result = Boolean.FALSE;
            logger.error("###comparewarningValue  比较 上报预警值 与 配置阀值 是否匹配 发生异常 ", e);
        }
        logger.info("###comparewarningValue  比较 上报预警值 与 配置阀值 是否匹配  结果 = " + result);
        return result;
    }



    public static void main(String[] args) {

        //上报的预警值
        List<Double> reportWarningValueList = new ArrayList<>();
        reportWarningValueList.add(101d);
        reportWarningValueList.add(4251d);

        //配置的阀值组
        String configWarningValueStr = "";
        configWarningValueStr = ">,100,and;be,4250-4300,no;";
        //configWarningValueStr = "<=,9000,no;";
        //configWarningValueStr = "<=,1,and;=,3,no;";

        Cabinet2WarningServiceImpl aa = new Cabinet2WarningServiceImpl();
        aa.compareWarningValue(reportWarningValueList, configWarningValueStr);
    }

}
