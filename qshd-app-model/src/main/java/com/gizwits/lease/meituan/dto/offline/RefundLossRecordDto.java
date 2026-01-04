package com.gizwits.lease.meituan.dto.offline;

import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

import java.math.BigDecimal;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : RefundLossRecordDto
 * @date :     2020/3/4 13:35
 * @description : 美团用户丢失退款
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class RefundLossRecordDto {

    //美团骑⼠标识

    private String mtDriverId;

    private String tradeNo;//美团侧订单号

    private String chargeOrderNo;//系统订单号
    /**
     * 扣除金额
     */
    private BigDecimal fee;

    private String remake;

    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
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

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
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

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getRemake() {
        return remake;
    }

    public void setRemake(String remake) {
        this.remake = remake;
    }
}
