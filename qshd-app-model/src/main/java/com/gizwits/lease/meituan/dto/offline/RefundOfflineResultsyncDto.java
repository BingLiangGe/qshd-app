package com.gizwits.lease.meituan.dto.offline;

/**
 * Copyright (C), 2018-2020, 骑士换电
 * FileName: RefundOfflineResultsync
 * Author:   fuzball
 * Date:     2020/1/6 9:58
 * Description: ⽤户线下退款结果推送
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundOfflineResultsyncDto {

    private String mtDriverId;//美团骑⼠标识

    private String tradeNo;//美团侧订单号

    private String paymentOrderId;//美团侧⽀付订单号

    private String refundNo;//美团侧退款单号

    private double refundValue=0;//退款⾦额

    private int refundType;//1 押⾦ 2 租⾦

    private int isAll=0;//1 全额 0 部分

    private int status=99;//60已发起 98 线下退款失败，可重试 99 退款失败 100 退款成功

    private String refundDesc;//退款描述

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

    public String getPaymentOrderId() {
        return paymentOrderId;
    }

    public void setPaymentOrderId(String paymentOrderId) {
        this.paymentOrderId = paymentOrderId;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public double getRefundValue() {
        return refundValue;
    }

    public void setRefundValue(double refundValue) {
        this.refundValue = refundValue;
    }

    public int getIsAll() {
        return isAll;
    }

    public void setIsAll(int isAll) {
        this.isAll = isAll;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getRefundDesc() {
        return refundDesc;
    }

    public void setRefundDesc(String refundDesc) {
        this.refundDesc = refundDesc;
    }

    public int getRefundType() {
        return refundType;
    }

    public void setRefundType(int refundType) {
        this.refundType = refundType;
    }
}
