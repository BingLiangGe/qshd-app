package com.gizwits.lease.qshd;

import com.gizwits.lease.qshd.wx.service.SendWxMsgService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-19 17:01
 * @Description: 启动监听
 */
@Component
public class TomcatStartFailListener  implements ApplicationListener<ApplicationFailedEvent>{

        @Autowired
        SendWxMsgService sendWxMsgService;


    @Override
    public void onApplicationEvent(ApplicationFailedEvent ApplicationFailedEvent) {

        sendWxMsgService.sendTomcatServiceStartStatus ("启动失败");
    }





}
