package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum BatteryLogNode {
    MAIN_WAREHOUSE(1,"总仓"),
    SEPARATE_WAREHOUSE(2,"分仓"),
    DB_COLLAR_USE(3,"DB领取"),
    DB_ENTERING_CABINET(4,"入柜"),
    BORROW_ELECTRICITY(5,"借电"),
    RETURN_ELECTRICITY(6,"还电"),
    CABINET_REPORT(7,"柜子打卡上报"),
    OCCUPY(8,"占用"),
    LOSE(9,"标记丢失"),
    CANCELLATION(10,"注销"),
    RECOVERY(11,"恢复"),
    RETURN_GOODS(12,"退货"),
    RETURN_FACTORY(13,"返厂"),
    RECLAIM(14,"回收"),



    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(BatteryLogNode.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    BatteryLogNode(Integer code, String desc) {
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
