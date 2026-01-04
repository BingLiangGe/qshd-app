package com.gizwits.lease.device.cabinet2;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-09 16:33
 * @Description: ${Description}
 */

public class CabinetDoorConfig {

    Integer ctrlFrom; //0 柜子自己禁用上报  1 业务后台控制禁用上报
    boolean forbidden_door;//true 禁用 false 启用
    Integer door_no;
    private String reason;


    public Integer getCtrlFrom() {
        return ctrlFrom;
    }

    public void setCtrlFrom(Integer ctrlFrom) {
        this.ctrlFrom = ctrlFrom;
    }

    public boolean isForbidden_door() {
        return forbidden_door;
    }

    public void setForbidden_door(boolean forbidden_door) {
        this.forbidden_door = forbidden_door;
    }

    public Integer getDoor_no() {
        return door_no;
    }

    public void setDoor_no(Integer door_no) {
        this.door_no = door_no;
    }

    public String getReason() {

        return reason;
    }

    public void setReason(String reason) {

        this.reason = reason;
    }

    @Override
    public String toString() {

        return "CabinetDoorConfig{" +
                "ctrlFrom=" + ctrlFrom +
                ", forbidden_door=" + forbidden_door +
                ", door_no=" + door_no +
                ", reason='" + reason + '\'' +
                '}';
    }
}
