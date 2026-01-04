package com.gizwits.lease.device.cabinet2.protocol;

import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.protocol
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-07 14:48
 * @Description: ${Description}
 */
@Data
public class CabinetOffLineEvent extends ApplicationEvent {

    String  cabinetMac;
    String offLineDesc;
    boolean onLine;

    public CabinetOffLineEvent(String cabinetMac) {
        super (cabinetMac);
        this.cabinetMac=cabinetMac;
    }
}
