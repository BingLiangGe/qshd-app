package com.gizwits.lease.enums;


import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum BatteryLogType {
    FIRST_WAREHOUSING(1,"首次入库"),
    TOTAL_WAREHOUSE_STORAGE(2, "总仓入库"),
    MAIN_WAREHOUSE_OUTLET(3,"调拨分仓"),
    WAREHOUSING_WAREHOUSE(4,"分仓入库"),
    WAREHOUSE_OUT(5,"调拨运营"),
    DB_COLLAR_USE(6,"BD领用"),
    DB_PUT_IN(7,"投放"),
    BATTERY_REPORTING(8,"电池打卡上报"),
    CABINET_REPORT(9,"柜子打卡上报"),
    OCCUPY(10,"占用"),
    LOSE(11,"丢失"),
    CANCELLATION(12,"注销"),
    RECOVERY(13,"恢复"),
    RECLAIM(14,"回收"),
    RETURN_GOODS(15,"退货"),
    RETURN_FACTORY(16,"返厂"),
    BATTERY_RETURN(17,"归还电池"),
    BORROW_BATTERY(18,"借出电池"),
    WAREHOUSE_OUTLET(19,"调拨总仓"),


    ;

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(BatteryLogType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    BatteryLogType(Integer code, String desc) {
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
