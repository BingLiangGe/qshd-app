package com.gizwits.boot.wx.utils;

import com.gizwits.boot.common.WebCommonConfig;
import com.gizwits.boot.utils.SysConfigUtils;
import org.apache.commons.lang.StringUtils;
import java.io.IOException;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.qshd.lease.wx.service
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-29 17:34
 * @Description: 发送给微信的服务
 */
public class SendWxMsgService {

    public static  void sendSysExceptionToWx(String content){
        try {
            WeChatMsgSend swx = new WeChatMsgSend ();
            String targetUsers = SysConfigUtils.get(WebCommonConfig.class).getNoticeSysExceptionUserList ();
            if (StringUtils.isEmpty (targetUsers)||"null".equals (targetUsers)){
                return;
            }
            String token = swx.getToken("wwcb9450b72afe2ead","R8PaoWyVL5-H9g4GXXeveBR8ZMWs5UWzEwibTvuMhQw");
            String postdata = swx.createpostdata(targetUsers, "text", 1000003, "content",content);
            String resp = swx.post("utf-8", WeChatMsgSend.CONTENT_TYPE,(new WeChatUrlData ()).getSendMessage_Url(), postdata, token);


        } catch (IOException e) {
            e.printStackTrace();
        }catch (Exception e){
            e.printStackTrace ();
        }
    }

}
