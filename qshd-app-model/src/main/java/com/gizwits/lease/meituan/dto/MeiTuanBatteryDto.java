package com.gizwits.lease.meituan.dto;

import javax.validation.constraints.NotNull;

public class MeiTuanBatteryDto {

    /**
     * 美团用户标识
     */
    @NotNull
    private String mtDriverId;

    /**
     *tid
     */
    private String tid;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }
}
