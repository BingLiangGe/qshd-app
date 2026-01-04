package com.gizwits.lease.device.cabinet2.ota.dto;

import com.gizwits.lease.device.cabinet2.*;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.order.entity.OrderBase;
import lombok.Data;

/**
 * @Author: zhousy
 * @CreateTime: 2020-05-22
 * @Description:
 */
public class CabinetWifiSwitchDto {

    private Boolean if_ap_on; //wifi

    public Boolean getIf_ap_on() {
        return if_ap_on;
    }

    public void setIf_ap_on(Boolean if_ap_on) {
        this.if_ap_on = if_ap_on;
    }
}
