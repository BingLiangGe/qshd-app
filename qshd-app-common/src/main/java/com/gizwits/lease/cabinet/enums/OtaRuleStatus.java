package com.gizwits.lease.cabinet.enums;


/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-20 15:03
 * @Description: ${Description}
 */

public enum  OtaRuleStatus {


    NOTSTART(0, "待开始"),
    RUNING(1, "进行中"),
    DONE(2, "结束"),


    ;

    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    OtaRuleStatus(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OtaRuleStatus get(Integer code) {
        for (OtaRuleStatus otaRuleStatus : values()) {
            if (otaRuleStatus.type.equals(code)) {
                return otaRuleStatus;
            }
        }
        return null;
    }

}
