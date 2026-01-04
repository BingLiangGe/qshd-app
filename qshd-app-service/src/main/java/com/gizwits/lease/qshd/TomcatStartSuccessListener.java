package com.gizwits.lease.qshd;

import com.gizwits.lease.qshd.wx.service.SendWxMsgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.qshd
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-31 16:34
 * @Description: tomcat 容器启动成功监听
 */
@Component
public class TomcatStartSuccessListener implements ApplicationRunner {

    @Autowired
    SendWxMsgService sendWxMsgService;

    @Override
    public void run(ApplicationArguments applicationArguments) throws Exception {
        sendWxMsgService.sendTomcatServiceStartStatus ("启动成功");
    }
}
