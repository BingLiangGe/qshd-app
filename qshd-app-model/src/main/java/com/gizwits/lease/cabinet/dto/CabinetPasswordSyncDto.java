package com.gizwits.lease.cabinet.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-17 16:00
 * @Description: ${Description}
 */

public class CabinetPasswordSyncDto {
    private String mac;
    private long timeStamp;  //毫秒

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public long getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(long timeStamp) {
        this.timeStamp = timeStamp;
    }

    @Override
    public String toString() {
        return "CabinetPasswordSyncDto{" +
                "mac='" + mac + '\'' +
                ", timeStamp=" + timeStamp +
                '}';
    }
}
