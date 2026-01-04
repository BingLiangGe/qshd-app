package com.gizwits.lease.refund.dto;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * author:   jw
 * date:     2020/03/25
 * description: 线下退款-退款失败重新提交更新信息
 * history:
 */
public class RefundOfflineUpdateDto {

    @NotNull(message = "退款单号不能为空")
    private String chargeOrderNo;//退款单号

    @NotNull(message = "银行卡卡号不能为空")
    private String cardNum;  //银行卡 卡号

    @NotNull(message = "银行卡户名不能为空")
    private String cardName;  //银行卡户名   xxx

    @NotNull(message = "银行卡类别不能为空")
    private String cardBank;  //银行卡类别   工商银行

    @NotNull(message = "开户行省不能为空")
    private String cardPrivnce;  //开户行省  广东省

    @NotNull(message = "开户行市不能为空")
    private String cardCity;  //开户行市     深圳市

    @NotNull(message = "开户行名称不能为空")
    private String cardOpenbank;  //开户行名称  广东省深圳市xxx支行
    /**
     * 银行编号
     */
    @NotNull(message = "银行编号不能为空")
    @NotEmpty(message = "银行编号不能为空")
    private String bankCode;

    private String remake;  //备注

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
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

    public String getRemake() {
        return remake;
    }

    public void setRemake(String remake) {
        this.remake = remake;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }

    @Override
    public String toString() {
        return "RefundOfflineUpdateDto{" +
                "chargeOrderNo='" + chargeOrderNo + '\'' +
                ", cardNum='" + cardNum + '\'' +
                ", cardName='" + cardName + '\'' +
                ", cardBank='" + cardBank + '\'' +
                ", cardPrivnce='" + cardPrivnce + '\'' +
                ", cardCity='" + cardCity + '\'' +
                ", cardOpenbank='" + cardOpenbank + '\'' +
                ", bankCode='" + bankCode + '\'' +
                ", remake='" + remake + '\'' +
                '}';
    }
}

