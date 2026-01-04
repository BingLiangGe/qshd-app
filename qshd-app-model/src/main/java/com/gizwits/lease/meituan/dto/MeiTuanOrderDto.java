package com.gizwits.lease.meituan.dto;

/**
 * zsy
 */
public class MeiTuanOrderDto {
    /**
     * 美团订单
     */
    private String scanOrderId;
    /**
     * 换电类型
     */
    private Integer type;

    private String cabinetSno;

    public String getScanOrderId() {
        return scanOrderId;
    }

    public void setScanOrderId(String scanOrderId) {
        this.scanOrderId = scanOrderId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }
}
