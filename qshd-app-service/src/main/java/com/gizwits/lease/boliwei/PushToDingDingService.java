package com.gizwits.lease.boliwei;

import cn.jiguang.common.utils.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.cabinet.enums.Cabinet2LogType;
import com.gizwits.lease.cabinet.enums.CabinetWarningType;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import com.gizwits.lease.cabinet2.log.service.Cabinet2LogService;
import com.gizwits.lease.cabinet2warning.dto.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCabinetLowBaterryInfo;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.dingding.dto.At;
import com.gizwits.lease.dingding.dto.DingDingPushMsgDto;
import com.gizwits.lease.dingding.dto.DingDingPushResponse;
import com.gizwits.lease.dingding.dto.Markdown;
import com.gizwits.lease.model.AccessToken;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.qshd.wx.service.SendWxMsgService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-20 18:11
 * @Description: ${Description}
 */
@Service
public class PushToDingDingService {

    Logger logger = LoggerFactory.getLogger(PushToDingDingService.class);

    @Autowired
    RedisService redisService;

    @Autowired
    DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    Cabinet2LogService cabinet2LogService;

    @Autowired
    SendWxMsgService sendWxMsgService;

    SimpleDateFormat format_ymdhms = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss


    /**
     * 柜子电池数少于三的时候推送通知给运维人员补充电池数据
     * @param param
     */
    @Async
    public void lowBatteryWarring(Device device, BoliweiHeartAParam param) {
        int Remaining = param.getBat_sum();
        int borrow_avail = param.getBorrow_avail();
        if (borrow_avail < 4) {
            DeviceExtCabinetDto deviceExtCabinetDto = deviceExtCabinetService.get(device.getSno());
            if (deviceExtCabinetDto != null) {
                String isSend = redisService.getlowBatteryCabinetMsgExpire(deviceExtCabinetDto.getMac());
                if (Objects.isNull(isSend)) {
                    DeviceCabinetLowBaterryInfo deviceCabinetLowBaterryInfo = new DeviceCabinetLowBaterryInfo();
                    deviceCabinetLowBaterryInfo.setWarningTime(new Date());
                    deviceCabinetLowBaterryInfo.setCabinetName(deviceExtCabinetDto.getName());
                    deviceCabinetLowBaterryInfo.setCabinetAddress(deviceExtCabinetDto.getAddress());
                    deviceCabinetLowBaterryInfo.setRemaining(Remaining + "");
                    deviceCabinetLowBaterryInfo.setBorrowAvail(borrow_avail + "");
                    redisService.cacheCabinetLowBatteryInfo(device.getMac(), deviceCabinetLowBaterryInfo);
                }

            }

        }
    }


    /**
     * 柜子离线频率过高
     * @param cabinetDevice
     *
     */
    public void pushDDWarningCabinetHighofflineFrequency(Device cabinetDevice){
        try {
        String cabinetMac = redisService.getCacheCabinetHighofflineFrequencyWarning (cabinetDevice.getMac ());
        if (StringUtils.isEmpty ( cabinetMac)){
            return;
        }
        String singleCabinetOffLineHightParam = SysConfigUtils.get(CommonSystemConfig.class).getSingleCabinetOffLineHightParam ();
        Integer warningTimeScope = Integer.valueOf (singleCabinetOffLineHightParam.split ("-")[0]);
        Integer warningOffLineCount= Integer.valueOf (singleCabinetOffLineHightParam.split ("-")[1]);
        long  beforeCurrentime= System.currentTimeMillis ()-warningTimeScope*60*1000;

        Date beforeDate = new Date (beforeCurrentime);
        EntityWrapper<Cabinet2Log> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("type", Cabinet2LogType.OFFLINE_LOG.getType ());
        entityWrapper.gt ("ctime",beforeDate);

       Integer offLineCount =  cabinet2LogService.selectCount (entityWrapper);
       if (offLineCount>warningOffLineCount){

           String singleCabinetOffLineHightPersonList = SysConfigUtils.get(CommonSystemConfig.class).getSingleCabinetOffLineHightNotePersonList ();
           List<String> atPersonList = Arrays.asList ( singleCabinetOffLineHightPersonList.split ("-"));

           DingDingPushMsgDto dingDingPushMsgDto = new DingDingPushMsgDto ();
           dingDingPushMsgDto.setMsgtype (DingDingPushMsgDto.msgtype_markdown);

           Markdown markdown = new Markdown ();
           markdown.setTitle ("柜子离线频率过高预警!");
           String context ="## `柜子离线频率过高预警` \n" +
                   " - 预警时间:"+format_ymdhms.format(new Date ())+" \n " +
                   " - 预警站点:"+cabinetDevice.getName ()+" \n " +
                   " - "+warningTimeScope+"分钟内离线: **"+offLineCount+"**"+" 次!!" ;
           markdown.setText (context);
           dingDingPushMsgDto.setMarkdown (markdown);
           At at = new At ();
           at.setAtMobiles (atPersonList);
           at.setIsAtAll (false);
           dingDingPushMsgDto.setAt (at);

            String markDownMsg = new Gson ().toJson (dingDingPushMsgDto);
           String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
           String url = HttpUtils.WEBHOOK_TOKEN_TEST;
           if ("prod".equals(pushType)){
               url = SysConfigUtils.get(CommonSystemConfig.class).getSingleCabinetOffLineHightDingDingUrl();
           }else{
               url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
           }
           String msg = HttpUtils.sendPushMes(url,markDownMsg);
           logger.info("柜子预警通知:"+msg);
           DingDingPushResponse response =  JSONObject.parseObject (msg,DingDingPushResponse.class);
            if ("ok".equals (response.getErrmsg ())&&0==response.getErrcode ()){
                redisService.cacheCabinetHighofflineFrequencyWarning (cabinetDevice.getMac ());
            }


           /*String targetUsers = SysConfigUtils.get(CommonSystemConfig.class).getSingleCabinetOffLineHightNoticeWxPersonList ();
           SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
           String currentTime = simpleFormat.format (new Date ());
           String exceptionData="站点:"+ cabinetDevice.getName ( )+"\n"
                   +"时间:"+currentTime+"\n"
                   +"柜子离线频率过高预警===>"+"\n"
                   +warningTimeScope+"分钟内离线: **"+offLineCount+"**"+" 次!!";
           sendWxMsgService.sendWxNoticeByUser (targetUsers,exceptionData);*/

       }

        } catch (Exception e) {
            logger.error ("柜子离线频率过高预警 处理异常");
            e.printStackTrace();

        }
    }

    public void pushDDWarningCabinetPowerFailure(Device cabinetDevice) {
        try {

            DingDingPushMsgDto dingDingPushMsgDto = new DingDingPushMsgDto();
            dingDingPushMsgDto.setMsgtype(DingDingPushMsgDto.msgtype_markdown);

            String singleCabinetOffLineHightPersonList = SysConfigUtils.get(CommonSystemConfig.class).getSingleCabinetOffLineHightNotePersonList();
            List<String> atPersonList = Arrays.asList(singleCabinetOffLineHightPersonList.split("-"));

            Markdown markdown = new Markdown();
            markdown.setTitle("柜子断电即将离线预警!");
            String context = "## `柜子断电即将离线预警` \n" +
                    " - 预警时间:" + format_ymdhms.format(new Date()) + " \n " +
                    " - 预警站点:" + cabinetDevice.getName() + " \n ";
            markdown.setText(context);
            dingDingPushMsgDto.setMarkdown(markdown);
            At at = new At();
            at.setAtMobiles(atPersonList);
            at.setIsAtAll(false);
            dingDingPushMsgDto.setAt(at);

            String markDownMsg = new Gson().toJson(dingDingPushMsgDto);
            String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
            String url = HttpUtils.WEBHOOK_TOKEN_TEST;
            if ("prod".equals(pushType)) {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDBatteryInfoWarningEarly();
            } else {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
            }
            String msg = HttpUtils.sendPushMes(url, markDownMsg);
            logger.info("柜子预警通知:" + msg);
            DingDingPushResponse response = JSONObject.parseObject(msg, DingDingPushResponse.class);
            if ("ok".equals(response.getErrmsg()) && 0 == response.getErrcode()) {
                redisService.cacheCabinetHighofflineFrequencyWarning(cabinetDevice.getMac());
            }


            /*String targetUsers = SysConfigUtils.get(CommonSystemConfig.class).getSingleCabinetOffLineHightNoticeWxPersonList();
            SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
            String currentTime = simpleFormat.format(new Date());
            String exceptionData = "站点:" + cabinetDevice.getName() + "\n"
                    + "时间:" + currentTime + "\n"
                    + "===>柜子断电即将离线预警" + "\n";
            sendWxMsgService.sendWxNoticeByUser(targetUsers, exceptionData);*/


        } catch (Exception e) {
            logger.error("柜子断电即将离线预警 处理异常");
            e.printStackTrace();

        }
    }
}
