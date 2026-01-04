package com.gizwits.lease.cabinet2.log.dto;

import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2.log.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-03 14:48
 * @Description: ${Description}
 */
@Data
public class Cabinet2LogEvent extends ApplicationEvent {

   Object msg;

    public Cabinet2LogEvent(Object msg) {
        super (msg);
        this.msg=msg;
    }
}
