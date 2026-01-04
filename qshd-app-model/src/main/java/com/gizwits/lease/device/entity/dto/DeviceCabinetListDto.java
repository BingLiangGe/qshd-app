package com.gizwits.lease.device.entity.dto;

public class DeviceCabinetListDto {
    private Integer syncContent;

    private String tid;

    private Integer mtMaxSize;

    private String nextKey;

    private String cabinetSnos;

    public Integer getSyncContent() {
        return syncContent;
    }

    public void setSyncContent(Integer syncContent) {
        this.syncContent = syncContent;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public Integer getMtMaxSize() {
        return mtMaxSize;
    }

    public void setMtMaxSize(Integer mtMaxSize) {
        this.mtMaxSize = mtMaxSize;
    }

    public String getNextKey() {
        return nextKey;
    }

    public void setNextKey(String nextKey) {
        this.nextKey = nextKey;
    }

    public String getCabinetSnos() {
        return cabinetSnos;
    }

    public void setCabinetSnos(String cabinetSnos) {
        this.cabinetSnos = cabinetSnos;
    }
}
