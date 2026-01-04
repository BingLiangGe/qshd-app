package com.gizwits.lease.usermessage.job;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.user.dto.UserMessageDto;
import com.gizwits.lease.user.entity.UserMessage;
import com.gizwits.lease.user.service.UserMessageService;
import com.gizwits.lease.websocket.service.WebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

/**
 * 消息推送轮询 临时增加的job  后期如果添加了MQ 可以移除
 */
@Component
@Configuration      //1.主要用于标记配置类，兼备Component的效果。
@EnableScheduling   // 2.开启定时任务
public class MessageJob  {

    protected static Logger logger = LoggerFactory.getLogger(MessageJob.class);

    @Autowired
    private UserMessageService userMessageService;

    @Autowired
    private WebSocketService webSocketService;

    @Scheduled(cron = "0 */1 * * * ?") //每1分钟执行一次
    public void dayFlow(){
//        logger.info("消息推送job开始");
        List<UserMessage> list = userMessageService.selectList(new EntityWrapper<UserMessage>().eq("status",0).groupBy("type"));
        for(UserMessage userMessage : list){
            Integer type = userMessage.getType();
            String message = userMessage.getMessage();
            UserMessageDto userMessageDto = new UserMessageDto();
            userMessageDto.setMsg(message);
            userMessageDto.setType(type);

//            logger.info("内容:"+JSON.toJSONString(userMessageDto));
//            logger.info("接受人Id:"+userMessage.getUserId());
            try {
                Integer i = webSocketService.sendMessageTo(JSON.toJSONString(userMessageDto),userMessage.getUserId());
                if(i.equals(1)){
                    userMessage.setStatus(1);
                    userMessageService.updateById(userMessage);
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
//        logger.info("消息推送结束");

    }

}
