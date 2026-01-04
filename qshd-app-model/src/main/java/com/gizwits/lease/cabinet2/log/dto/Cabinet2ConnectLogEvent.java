package com.gizwits.lease.cabinet2.log.dto;

import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2.log.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-25 11:51
 * @Description: 柜子和服务端建立连接的事件
 */
@Data
public class Cabinet2ConnectLogEvent  extends ApplicationEvent {

    Cabinet2Log cabinet2Log;

    public Cabinet2ConnectLogEvent(Cabinet2Log cabinet2Log) {
        super (cabinet2Log);
        this.cabinet2Log=cabinet2Log;
    }
}