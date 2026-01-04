package com.gizwits.lease.device.dto;

import lombok.Data;

@Data
public class DevicePinListDto {
    private String mac;
    private String timeStamp;

    @Override
    public String toString() {
        return "DevicePinListDto{" +
                "mac='" + mac + '\'' +
                ", timeStamp='" + timeStamp + '\'' +
                '}';
    }
}
