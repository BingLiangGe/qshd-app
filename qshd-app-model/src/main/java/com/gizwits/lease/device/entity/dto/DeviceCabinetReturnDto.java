package com.gizwits.lease.device.entity.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DeviceCabinetReturnDto {

    private List<Map<String,Object>> cabinetList;

    private ArrayList<Object> doorList;

    public List<Map<String, Object>> getCabinetList() {
        return cabinetList;
    }

    public void setCabinetList(List<Map<String, Object>> cabinetList) {
        this.cabinetList = cabinetList;
    }

    public ArrayList<Object> getDoorList() {
        return doorList;
    }

    public void setDoorList(ArrayList<Object> doorList) {
        this.doorList = doorList;
    }
}
