package com.gizwits.lease.meituan.dto;


import org.hibernate.validator.constraints.NotEmpty;

/**
 * @author jw
 * @date 2019/12/23 14:59
 * @description ⽤户缴费信息推送
 */
public class PaymentInfoSyncDto {

    /**
     * List<TradeOrderInfo> 的json字符串
     */
    @NotEmpty
    private String tradeList;
    /**
     * 美团骑⼿信息唯⼀标识
     */
    @NotEmpty
    private String mtDriverId;
    /**
     * 日志标识
     */
    private String tid;

    public String getTradeList() {
        return tradeList;
    }

    public void setTradeList(String tradeList) {
        this.tradeList = tradeList;
    }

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

    @Override
    public String toString() {
        return "PaymentinFoSyncDto{" +
                "tradeList='" + tradeList + '\'' +
                ", mtDriverId='" + mtDriverId + '\'' +
                '}';
    }
}
