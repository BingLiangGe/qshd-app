package com.gizwits.lease.meituan.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.annotation.Query;
import com.gizwits.boot.base.Constants;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import javax.xml.crypto.Data;

/**
 * Copyright (C), 2018-2020, 骑士换电
 * FileName: MeituanRefundListQueryDto
 * Author:   fuzball
 * Date:     2020/1/10 12:00
 * Description: 运营后台，财务审核退款结果
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class MeituanbackendRefundApplyDto {
    //要审核的id
    @NotNull
    private int id;
    //@NotNull(message = "银行卡卡号不能为空")
    private String cardNum;  //银行卡 卡号

    //@NotNull(message = "银行卡户名不能为空")
    private String cardName;  //银行卡户名   xxx

    //@NotNull(message = "银行卡类别不能为空")
    private String cardBank;  //银行卡类别   工商银行

    private String cardPrivnce;  //开户行省  广东省

    private String cardCity;  //开户行市     深圳市

    private String cardOpenbank;  //开户行名称  广东省深圳市xxx支行
    /**
     * 银行编号
     */
    //@NotNull(message = "银行编号不能为空")
    //@NotEmpty(message = "银行编号不能为空")
    private String bankCode;

    //要审核的状态 审批状态  1待审核 ，2 已通过   3审批失败    4 已退款
    @NotNull
    private int applyStatus;
    //备注
    private String remake;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(int applyStatus) {
        this.applyStatus = applyStatus;
    }

    public String getRemake() {
        return remake;
    }

    public void setRemake(String remake) {
        this.remake = remake;
    }

    public String getCardNum() {
        return cardNum;
    }

    public void setCardNum(String cardNum) {
        this.cardNum = cardNum;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public String getCardBank() {
        return cardBank;
    }

    public void setCardBank(String cardBank) {
        this.cardBank = cardBank;
    }

    public String getCardPrivnce() {
        return cardPrivnce;
    }

    public void setCardPrivnce(String cardPrivnce) {
        this.cardPrivnce = cardPrivnce;
    }

    public String getCardCity() {
        return cardCity;
    }

    public void setCardCity(String cardCity) {
        this.cardCity = cardCity;
    }

    public String getCardOpenbank() {
        return cardOpenbank;
    }

    public void setCardOpenbank(String cardOpenbank) {
        this.cardOpenbank = cardOpenbank;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
}
