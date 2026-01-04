package com.gizwits.lease.meituan.dto;

/**
 * @author jw
 * @date 2019/12/30 10:50
 * @description
 */
public class PaymentInfoSyncResultQueryDto {
    /**
     * 美团骑⼠标识
     */
    private String mtDriverId;
    /**
     * 美团侧交易订单号列表
     */
    private String tradeNos;
    /**
     * 日志标识
     */
    private String tid;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public String getTradeNos() {
        return tradeNos;
    }

    public void setTradeNos(String tradeNos) {
        this.tradeNos = tradeNos;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    @Override
    public String toString() {
        return "PaymentInfoSyncResultQueryDto{" +
                "mtDriverId='" + mtDriverId + '\'' +
                ", tradeNos='" + tradeNos + '\'' +
                '}';
    }
}
