package com.gizwits.lease.meituan.dto.offline;

import javax.validation.constraints.NotNull;

/**
 * Copyright (C), 2018-2020, 骑士换电
 * FileName: RefundCheckDto
 * Author:   fuzball
 * Date:     2020/1/6 12:00
 * Description: 检测用户能否进行退款
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundCheckDto {
    private String mtDriverId;//美团骑⼠标识

    @NotNull
    private String refundNo;//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
    @NotNull
    private String tradeNo;//美团侧订单号
    @NotNull
    private int refundType = 1;//退款类型1 押⾦ 2 租⾦
    //是否可退 1可退 0不可退
    private int refundable = 0;
    //退款⾦额
    private double refundValue = 0;
    //是否全部退款1 全部退 0 部分退
    private int isAll = 0;
    //退款说明，解释
    private String refundDesc;
    //系统绑定订单号
    private String chageOrderNo;
    //省份
    private String province;
    //城市
    private String city;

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

    public int getRefundable() {
        return refundable;
    }

    public void setRefundable(int refundable) {
        this.refundable = refundable;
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

    public String getRefundDesc() {
        return refundDesc;
    }

    public void setRefundDesc(String refundDesc) {
        this.refundDesc = refundDesc;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public String getChageOrderNo() {
        return chageOrderNo;
    }

    public void setChageOrderNo(String chageOrderNo) {
        this.chageOrderNo = chageOrderNo;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "RefundCheckDto{" +
                "mtDriverId='" + mtDriverId + '\'' +
                ", refundNo='" + refundNo + '\'' +
                ", tradeNo='" + tradeNo + '\'' +
                ", type=" + refundType +
                ", refundable=" + refundable +
                ", refundValue=" + refundValue +
                ", isAll=" + isAll +
                ", refundDesc='" + refundDesc + '\'' +
                ", chageOrderNo='" + chageOrderNo + '\'' +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                '}';
    }

    public int getRefundType() {
        return refundType;
    }

    public void setRefundType(int refundType) {
        this.refundType = refundType;
    }
}
