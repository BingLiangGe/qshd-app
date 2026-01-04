package com.gizwits.lease.device.cabinet2.protocol;

import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.netty.event
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-25 11:27
 * @Description: ${Description}
 */
@Data
public class FromCabinetEvent extends ApplicationEvent {

    CabinetAndrProtocol cabinetAndrProtocol;
    Integer router;   //FromCabinetEventRouter.java

    public FromCabinetEvent(Object source) {
        super(source);

    }


}
