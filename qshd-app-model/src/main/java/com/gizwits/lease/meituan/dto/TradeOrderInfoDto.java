package com.gizwits.lease.meituan.dto;

/**
 * @author jw
 * @date 2019/12/23 15:09
 * @description 缴费订单信息
 */
public class TradeOrderInfoDto {
    /**
     * 交易单号
     */
    private String tradeNo;
    /**
     * ⽀付单号
     */
    private String paymentOrderId;
    /**
     * packageId
     */
    private Long packageId;
    /**
     * price
     */
    private Double price;
    /**
     * payTime
     */
    private Long payTime;
    /**
     * 1 押⾦ 2 租⾦
     */
    private Integer type;
    /**
     * cityId
     */
    private Integer cityId;
    /**
     * 日志标识
     */
    private String tid;

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public String getPaymentOrderId() {
        return paymentOrderId;
    }

    public void setPaymentOrderId(String paymentOrderId) {
        this.paymentOrderId = paymentOrderId;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Long getPayTime() {
        return payTime;
    }

    public void setPayTime(Long payTime) {
        this.payTime = payTime;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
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

    @Override
    public String toString() {
        return "TradeOrderInfoDto{" +
                "tradeNo='" + tradeNo + '\'' +
                ", paymentOrderId='" + paymentOrderId + '\'' +
                ", packageId=" + packageId +
                ", price=" + price +
                ", payTime=" + payTime +
                ", type=" + type +
                ", cityId=" + cityId +
                '}';
    }
}
