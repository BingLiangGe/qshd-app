package com.gizwits.lease.company.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 财务租金
 * Created by zsy on 2019/01/09.
 */
public class CompanyFinanceDepositDto implements Serializable {

    public static final Integer BALANCE = 1;  //余额充值
    public static final Integer BOND= 2;  //保证金充值
    public static final Integer IRREVERSIBLE_BALANCE = 3; //不可退余额

    public static final Integer DISCOUNT = 1;  //不可退余额（优惠）
//    public static final Integer NO_DISCOUNT = 2;  //不可退余额(不优惠)

    /**
     * 企业ID
     */
    private Integer companyId;

    /**
     * 操作金额
     */
    private double fee;

    /**
     *  操作类型 1 租金   2 保证金  3  不可退余额
     */
    private Integer type;

    /**
     * 优惠类型（充值不可退余额选择）：1 不优惠 2 优惠
     */
    private Integer discountType;


    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getDiscountType() {
        return discountType;
    }

    public void setDiscountType(Integer discountType) {
        this.discountType = discountType;
    }
}
