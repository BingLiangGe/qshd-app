package com.gizwits.lease.qshd;

import com.gizwits.lease.qshd.wx.service.SendWxMsgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.qshd
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-31 17:01
 * @Description: tomcat 容器关闭监听
 */
@Component
public class TomcatCloseListener implements ApplicationListener<ContextClosedEvent> {

    @Autowired
    SendWxMsgService sendWxMsgService;

    @Override
    public void onApplicationEvent(ContextClosedEvent contextClosedEvent) {
        sendWxMsgService.sendTomcatServiceStartStatus ("服务关闭!!!");
    }
}
