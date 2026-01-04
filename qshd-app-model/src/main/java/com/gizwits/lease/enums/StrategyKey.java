package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum StrategyKey {
    REGISTER(1, "注册"),
    REAL_NAME_AUTHENTICATION(2, "实名认证"),
    DEPOSIT_RECHARGE(3, "押金充值"),
    MONTHLY_CARD_PURCHASE(4,"月卡充值"),
    LOG_IN_AND_PUNCH_IN(5,"登录打卡"),
    OLD_WITH_NEW(6,"老带新"),
    RENT_BREAK(7,"断租"),
    OVER_RENT(8,"超租"),
    LOSE(9,"丢失"),
    BLACKLIST(10,"黑名单"),
    OVERDUE_INTEGRAL(11,"积分过期"),
    RENT_WITHDRAWAL(12,"退租"),
    MANUAL_BLACKLIST(13,"手动黑名单"),
    RETIREMENT(14,"退押"),
    DOUBLE_ELEVEN_ACTIVITIES(15,"双十一活动"),
    BUY_COUPON_ACTIVITIES(16,"购买优惠券活动"),
    ;

    private Integer code;
    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(StrategyKey.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    StrategyKey(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static String getDesc(Integer code) {
        return codeToDesc.get(code);
    }
}
