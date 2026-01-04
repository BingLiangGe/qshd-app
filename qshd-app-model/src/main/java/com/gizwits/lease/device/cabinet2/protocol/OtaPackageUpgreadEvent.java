package com.gizwits.lease.device.cabinet2.protocol;

import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.protocol
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-27 10:26
 * @Description: ${Description}
 */
@Data
public class OtaPackageUpgreadEvent extends ApplicationEvent {

    CabinetAndrProtocol cabinetAndrProtocol;
    public OtaPackageUpgreadEvent(CabinetAndrProtocol cabinetAndrProtocol) {
        super (cabinetAndrProtocol);
        this.cabinetAndrProtocol=cabinetAndrProtocol;
    }
}
