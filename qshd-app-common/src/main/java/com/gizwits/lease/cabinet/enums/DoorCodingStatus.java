package com.gizwits.lease.cabinet.enums;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-05 16:17
 * @Description: 柜门是否进行编码了  0 未编码 1 编码
 */
public enum  DoorCodingStatus {

    UNCODED(0, "未编码"),
    CODED(1, "编码"),


    ;

    Integer status;
    String desc;

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    DoorCodingStatus(Integer status, String desc) {

        this.status = status;
        this.desc = desc;
    }

    public static DoorCodingStatus get(Integer code) {
        for (DoorCodingStatus doorCodingStatus : values()) {
            if (doorCodingStatus.status.equals(code)) {
                return doorCodingStatus;
            }
        }
        return null;
    }
}
