package com.gizwits.lease.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultFindDto;
import com.qshd.util.kafka.QshdKafkaProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;


/**
 * 美团消息主动推送
 */
@Component
public class MeituanPushLogUtil {

    private static final Logger logger = LoggerFactory.getLogger(MeituanPushLogUtil.class);
    @Autowired
    @Qualifier("meituanOfflinerefundresultsync")
    private QshdKafkaProducer meituanOfflinerefundresultsync;

    @Autowired
    @Qualifier("meituanIncrementsync")
    private QshdKafkaProducer meituanIncrementsync;

    /**
     * 美团线下 退款结果推送
     * @param findDto
     */
    public void meituanOfflinerefundresultsync(RefundOfflineResultFindDto  findDto){

        try {
            logger.info("发起美团线下退款主动推送={}",JSONObject.toJSONString(findDto));
            meituanOfflinerefundresultsync.send(JSONObject.toJSONString(findDto));
        } catch (Exception e) {
            logger.error("美团线下 退款结果推送kafka异常：{}",e);
        }
    }

    /**
     * 美团
     * 新增收费管理地区主动推送
     * 新增换电柜主动推送
     */
    public void meituanIncrementsync(JSONArray jsonArray){
        try {
            logger.info("新增 收费/换电柜 主动推送主动推送={}",jsonArray.toJSONString());
            meituanIncrementsync.send(JSONObject.toJSONString(jsonArray));
        } catch (Exception e) {
            logger.error("新增设备和收费主动推送={}",jsonArray.toJSONString());
            logger.error("美团新增收费或新增换电柜主动推送kafka异常：{}",e);
        }
    }


}
