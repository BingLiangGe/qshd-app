package com.gizwits.lease.cabinet.dto;

public enum CabinetPasswordStatus {
    NEWGENERATION(1,"新生成"),
    ALREADYUSED(2,"已领用"),
    CONSUMED(3,"已消费"),
    EXPIRED(4,"已过期");

    Integer status;
    String msg;

    CabinetPasswordStatus(int status , String msg) {
        this.status = status;
        this.msg = msg;
    }

    public Integer getStatus() {
        return status;
    }

    public String getMsg() {
        return msg;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public static CabinetPasswordStatus get(Integer status) {
        for (CabinetPasswordStatus passwordStatus : values()) {
            if (passwordStatus.status.equals(status)) {
                return passwordStatus;
            }
        }
        return null;
    }
}
