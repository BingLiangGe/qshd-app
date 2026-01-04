package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum ActivityLotteryRecordLv {
    THE_FIRST_PRIZE(1,"一等奖"),
    SECOND_AWARD(2,"二等奖"),
    THIRD_AWARD(3,"三等奖"),
    FOUR_PRIZE(4,"4等奖")

    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(ActivityLotteryRecordLv.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    ActivityLotteryRecordLv(Integer code, String desc) {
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
