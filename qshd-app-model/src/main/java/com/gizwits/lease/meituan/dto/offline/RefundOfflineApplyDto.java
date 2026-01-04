package com.gizwits.lease.meituan.dto.offline;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

/**
 * copyright (c), 2018-2019, 骑士换电
 * filename: 线下退款-提交申请
 * author:   fuzball
 * date:     2019/12/26 16:33
 * description: 线下退款-H5页面提交申请参数给财务审批
 * history:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundOfflineApplyDto {

    //美团骑⼠标识
    @NotNull(message = "美团ID不能为空")
    private String mtDriverId;
    @NotNull(message = "退款单号不能为空")
    private String refundNo;//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
    @NotNull(message = "订单号不能为空")
    private String tradeNo;//美团侧订单号
    @NotNull(message = "退款类型不能为空")
    private int refundType = 1;//退款类型1 押⾦ 2 租⾦

    @NotNull(message = "回跳URL不能为空")
    private String callbackUrl;//回跳URL
    @NotNull(message = "银行卡卡号不能为空")
    private String cardNum;//银行卡 卡号
    @NotNull(message = "银行卡户名不能为空")
    private String cardName;//银行卡户名   xxx
    @NotNull(message = "美团ID不能为空")
    private String cardBank;//银行卡类别   工商银行
    @NotNull(message = "开户行省不能为空")
    private String cardPrivnce;//开户行省  广东省
    @NotNull(message = "开户行市不能为空")
    private String cardCity;//开户行市     深圳市
    @NotNull(message = "开户行名称不能为空")
    private String cardOpenbank;//开户行名称  广东省深圳市xxx支行

    /**
     * 银行编号
     */
    //@NotNull(message = "银行编号不能为空")
    //@NotEmpty(message = "银行编号不能为空")
    private String bankCode;

    private String remake;//备注


    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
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

    public String getCardNum() {
        return cardNum;
    }

    public void setCardNum(String cardNum) {
        this.cardNum = cardNum;
    }

    public int getRefundType() {
        return refundType;
    }

    public void setRefundType(int refundType) {
        this.refundType = refundType;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
}

