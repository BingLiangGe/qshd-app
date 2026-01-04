package com.gizwits.lease.meituan.dto;

/**
 * @author jw
 * @date 2019/12/30 11:20
 * @description
 */
public class PaymentNotifyResultDto {
    /**
     * 美团骑⼠标识
     */
    private String mtDriverId;
    /**
     * 交易单号
     */
    private String tradeNo;
    /**
     * 1 押⾦ 2 租⾦
     */
    private Integer type;
    /**
     * 是否重复⽀付 1 是 0 不是
     */
    private Integer isRepeatPayment;
    /**
     * 租⾦到期时间戳 秒
     */
    private Long rentExpire;
    /**
     * cityId
     */
    private Integer cityId;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getIsRepeatPayment() {
        return isRepeatPayment;
    }

    public void setIsRepeatPayment(Integer isRepeatPayment) {
        this.isRepeatPayment = isRepeatPayment;
    }

    public Long getRentExpire() {
        return rentExpire;
    }

    public void setRentExpire(Long rentExpire) {
        this.rentExpire = rentExpire;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    @Override
    public String toString() {
        return "PaymentNotifyResultDto{" +
                "mtDriverId='" + mtDriverId + '\'' +
                ", tradeNo='" + tradeNo + '\'' +
                ", type=" + type +
                ", isRepeatPayment=" + isRepeatPayment +
                ", rentExpire=" + rentExpire +
                ", cityId=" + cityId +
                '}';
    }
}
