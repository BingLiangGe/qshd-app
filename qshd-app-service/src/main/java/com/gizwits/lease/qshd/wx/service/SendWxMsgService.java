package com.gizwits.lease.qshd.wx.service;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.qshd.lease.wx.service
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-29 17:34
 * @Description: 发送给微信的服务
 */
@Service
public class SendWxMsgService {

    private  Logger logger = LoggerFactory.getLogger(SendWxMsgService.class);

    @Value("${spring.profiles}")
    private   String runEnv ;

    @Value ("${micro.service.name}")
    private String appName;

    private String getRunEnvDesc(String runEnv){
        String env="";
        if ("dev".equals (runEnv)){
            env="开发环境---->";
        }else if ("uat".equals (runEnv)){
            env="[测试环境]---->";
        }else if ("prod".equals (runEnv)){
            env="【生产环境】=====>";
        }else if ("prod-bat".equals (runEnv)){
            env="电池生产环境";
        }

        return env;
    }

    public  void sendTomcatServiceStartStatus(String content){
        String env =getRunEnvDesc (runEnv);
        logger.warn ("{}在{}=============={}",appName,env,content);
        String result = appName+"在"+env+content;
        WeChatMsgSend swx = new WeChatMsgSend ();
        try {
        String targetUsers = SysConfigUtils.get(CommonSystemConfig.class).getNoticeTomcatStartUserList();

            String token = swx.getToken("wwcb9450b72afe2ead","R8PaoWyVL5-H9g4GXXeveBR8ZMWs5UWzEwibTvuMhQw");
            String postdata = swx.createpostdata(targetUsers, "text", 1000003, "content",result);
            String resp = swx.post("utf-8", WeChatMsgSend.CONTENT_TYPE,(new WeChatUrlData ()).getSendMessage_Url(), postdata, token);
//            logger.info ("获取到的token======>" + token);
//            logger.info ("请求数据======>" + postdata);
//            logger.info ("发送微信的响应数据======>" + resp);

        } catch (IOException e) {
            e.printStackTrace();
        }catch (Exception e){
            e.printStackTrace ();
        }
    }


    public  void sendWxNoticeByUser(String userArrayStr,String content){
        try {
            WeChatMsgSend swx = new WeChatMsgSend ();

            String token = swx.getToken("wwcb9450b72afe2ead","R8PaoWyVL5-H9g4GXXeveBR8ZMWs5UWzEwibTvuMhQw");
            String postdata = swx.createpostdata(userArrayStr, "text", 1000003, "content",content);
            String resp = swx.post("utf-8", WeChatMsgSend.CONTENT_TYPE,(new WeChatUrlData ()).getSendMessage_Url(), postdata, token);
//            logger.info ("获取到的token=====>" + token);
//            logger.info ("请求数据=====>" + postdata);
//            logger.info ("发送微信的响应数据=====>" + resp);
        } catch (IOException e) {
            e.printStackTrace();
        }catch (Exception e){
            e.printStackTrace ();
        }
    }
}
