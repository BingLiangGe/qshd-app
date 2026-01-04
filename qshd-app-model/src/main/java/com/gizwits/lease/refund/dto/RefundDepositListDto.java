package com.gizwits.lease.refund.dto;


import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author fuzball
 * @Description 退款列表
 * @Date 2020/3/31 17:36
 * @Param
 * @return
 **/
public class RefundDepositListDto {

    private String chargeOrderNo;//退款单号

    private BigDecimal chargeOrderFee;  //订单金额

    private BigDecimal refundMoney;  //退款金额
    private Integer chargeOrderStatus;//押金订单状态，正常申请后为已退款
    private String province;
    private String city;
    private Integer walletType;
    private String walletName;
    private Integer cardYaer;  //过期时间

    private Date paytime;  //付款时间

    private String cardNum;  //银行卡 卡号

    private String cardName;  //银行卡户名   xxx

    private String cardBank;  //银行卡类别   工商银行

    private String cardPrivnce;  //开户行省  广东省

    private String cardCity;  //开户行市     深圳市

    private String cardOpenbank;  //开户行名称  广东省深圳市xxx支行
    /**
     * 银行编号
     */
    private String bankCode;
    /**
     * 查询退款创建时间
     */
    private Date refundctime;
    /**
     * 退款更新时间
     */
    private Date refundutime;

    /**
     * 退款类型描述   1 押⾦ 2 租⾦
     */
    private String refundTypeDesc;

    /**
     * 退款结果
     */
    private String reason;
    /**
     * 审批状态描述
     */
    private String applyStatusDesc;
    /**
     * 审批状态
     */
    private Integer applyStatus;

    private String remake;  //备注
    /**
     * 支付状态
     */
    private Integer payType;

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }

    public BigDecimal getRefundMoney() {
        return refundMoney;
    }

    public void setRefundMoney(BigDecimal refundMoney) {
        this.refundMoney = refundMoney;
    }


    public Integer getCardYaer() {
        return cardYaer;
    }

    public void setCardYaer(Integer cardYaer) {
        this.cardYaer = cardYaer;
    }

    public Date getPaytime() {
        return paytime;
    }

    public void setPaytime(Date paytime) {
        this.paytime = paytime;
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

    public Date getRefundctime() {
        return refundctime;
    }

    public void setRefundctime(Date refundctime) {
        this.refundctime = refundctime;
    }

    public Date getRefundutime() {
        return refundutime;
    }

    public void setRefundutime(Date refundutime) {
        this.refundutime = refundutime;
    }

    public String getRefundTypeDesc() {
        return refundTypeDesc;
    }

    public void setRefundTypeDesc(String refundTypeDesc) {
        this.refundTypeDesc = refundTypeDesc;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getApplyStatusDesc() {
        return applyStatusDesc;
    }

    public void setApplyStatusDesc(String applyStatusDesc) {
        this.applyStatusDesc = applyStatusDesc;
    }

    public BigDecimal getChargeOrderFee() {
        return chargeOrderFee;
    }

    public void setChargeOrderFee(BigDecimal chargeOrderFee) {
        this.chargeOrderFee = chargeOrderFee;
    }

    public Integer getWalletType() {
        return walletType;
    }

    public void setWalletType(Integer walletType) {
        this.walletType = walletType;
    }

    public String getWalletName() {
        return walletName;
    }

    public void setWalletName(String walletName) {
        this.walletName = walletName;
    }

    public Integer getChargeOrderStatus() {
        return chargeOrderStatus;
    }

    public void setChargeOrderStatus(Integer chargeOrderStatus) {
        this.chargeOrderStatus = chargeOrderStatus;
    }

    public Integer getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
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

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }
}

