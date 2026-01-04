package com.gizwits.lease.enums;

import java.util.HashMap;
import java.util.Map;

public enum CapitalFlowType {
    OLD_USER_BALANCE_STATISTICS(0,"老用户余额统计"),
    OLD_COMPANY(1,"企业保证金统计"),
    OLD_STATION_USER(2,"站长用户统计"),
    SELF_PAID_MONTHLY_RENT(3,"自费月租"),
    ENTERPRISE_PAYMENT_RENT(4,"企业代缴月租"),
    OLD_ENTERPRISE_BALANCE(5,"企业余额统计"),
    MARGIN_RECHARGE(6,"保证金充值"),
    STATION_MASTER_RACING_NEW_RETURN(7,"站长拉新返利"),
    DEDUCTION_DEPOSIT_ENTERPRISES(8,"企业押金扣除"),
    USER_DEPOSIT_DEDUCTION(9,"用户押金扣除"),
    USES_MONTHLY_RENT_DEDUCTION(10,"用户月租扣除"),
    MONTHLY_RENT_REFUND(11,"月租退款"),
    DEPOSIT_REFUND(12,"押金退款"),
    STATION_MASTER_CASH(13,"站长提现"),
    CUSTOMER_SERVICE_PROVIDES_PREFERENTIAL_VOUCHERS(14,"客服发放优惠卷"),
    RETURN_CREDITS(15,"美团返惠抵扣"),
    OLD_WITH_NEW_COUPONS(16,"老带新优惠卷"),
    DEDUCTION_OF_OVERDUE_DEPOSIT(17,"逾期押金扣除每日"),
    BATTERY_RECOVERY_DEDUCTION_MONTHLY_CARD_REVOCATION(18,"电池找回扣除撤销"),
    BATTERIES_RECEIVE_OVERDUE_DEDUCTIONS(19,"电池找回逾期扣款"),
    DEPOSIT_EXPENSE(20,"自费押金充值"),
    ENTERPRISES_RETURN_MONTHLY_RENT(21,"企业退回月租"),
    DOUBLE_ELEVEN_ACTIVITIES(22,"双十一活动"),
    OPEN_CITY_ACTIVITIES(23,"开城活动"),
    BUY_COUPON_ACTIVITIES(24,"购买优惠券活动"),
    OVERDUE_MONEY_PAY(25,"逾期金额补缴"),
    OVERDUE_MONEY_DEPOSIT_PAY(26,"押金退款补扣逾期金额"),
    DELAY_DEPOSIT_SERVICE(27,"延缴押金服务费"),
    LEASECAR_SERVICE(28,"车电租赁服务费"),

    ;

    private final Integer code;
    private final String message;

    public static String get(Integer code) {
        for (CapitalFlowType capitalFlowType : values()) {
            if (capitalFlowType.code.equals(code)) {
                return capitalFlowType.getMessage();
            }
        }
        return null;
    }

    CapitalFlowType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    private static Map map = new HashMap<>();
    static {
        for (CapitalFlowType status : CapitalFlowType.values()) {
            map.put(status.code, status);
        }
    }

    public static CabinetStatus valueOf(Integer code) {
        return (CabinetStatus) map.get(code);
    }
}
