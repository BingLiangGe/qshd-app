package com.gizwits.lease.user.dto;

public class MeiTuanUserDto {

    /**
     * 美团用户标识
     */
    private String mtDriverId;

    /**
     * 美团城市id
     */
    private Integer cityId;

    /**
     *tid
     */
    private String tid;

    /**
     * 0 押⾦和租⾦ 1 押⾦ 2 租⾦
     */
    private Integer type;

    /**
     * ⼆维码内容
     */
    private String qrCode;

    /**
     * 美团侧扫码订单号 （幂等标识符）
     */
    private String scanOrderId;

    /**
     * 业务类型 0 借/换 1 借 2 换 3 还
     （传0时，供应商需按照骑⼿⽬前持有电
     池状态，判断是借还是换电池）
     */
    private Integer businessType;

    /**
     * 电池电压值（如果有选择电池需要传）
     */
    private Integer voltage;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getScanOrderId() {
        return scanOrderId;
    }

    public void setScanOrderId(String scanOrderId) {
        this.scanOrderId = scanOrderId;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public Integer getVoltage() {
        return voltage;
    }

    public void setVoltage(Integer voltage) {
        this.voltage = voltage;
    }
}
