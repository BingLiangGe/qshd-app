package com.gizwits.lease.device.entity.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DeviceMyBatteryDto {

    private String mtDriverId;

    private List<Map<String,Object>> brrowBatteryInfos;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public List<Map<String, Object>> getBrrowBatteryInfos() {
        return brrowBatteryInfos;
    }

    public void setBrrowBatteryInfos(List<Map<String, Object>> brrowBatteryInfos) {
        this.brrowBatteryInfos = brrowBatteryInfos;
    }
}
