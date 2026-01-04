package com.gizwits.lease.meituan.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.annotation.Query;
import com.gizwits.boot.base.Constants;

import javax.xml.crypto.Data;

/**
 * Copyright (C), 2018-2020, 骑士换电
 * FileName: MeituanRefundListQueryDto
 * Author:   fuzball
 * Date:     2020/1/10 12:00
 * Description: 美团线下退款申请列表，后台展示请求参数
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class MeituanRefundListQueryDto {
    /**
     * 审核状态
     */
    @Query(field = "apply_status", operator = Query.Operator.eq)
    private  Integer applyStatus;

    @Query(field = "user_id", operator = Query.Operator.eq)
    private Integer userId;

    @Query(field = "mt_driver_id", operator = Query.Operator.eq)
    private String mtDeviceId;

    @Query(field = "charge_order_no", operator = Query.Operator.like)
    private String chargeOrderNo;

    @Query(field = "user_nickname", operator = Query.Operator.like)
    private String nickanme;

    @Query(field = "card_name", operator = Query.Operator.like)
    private String cardname;

    @Query(field = "refund_type", operator = Query.Operator.eq)
    private Integer type;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN)
    @Query(field = "ctime", operator = Query.Operator.ge)
    private Data stattime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN)
    @Query(field = "ctime", operator = Query.Operator.le)
    private Data endtime;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMtDeviceId() {
        return mtDeviceId;
    }

    public void setMtDeviceId(String mtDeviceId) {
        this.mtDeviceId = mtDeviceId;
    }

    public String getNickanme() {
        return nickanme;
    }

    public void setNickanme(String nickanme) {
        this.nickanme = nickanme;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Data getStattime() {
        return stattime;
    }

    public void setStattime(Data stattime) {
        this.stattime = stattime;
    }

    public Data getEndtime() {
        return endtime;
    }

    public void setEndtime(Data endtime) {
        this.endtime = endtime;
    }

    public String getCardname() {
        return cardname;
    }

    public void setCardname(String cardname) {
        this.cardname = cardname;
    }

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }

    public Integer getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(Integer applyStatus) {
        this.applyStatus = applyStatus;
    }
}
