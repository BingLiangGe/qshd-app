package com.gizwits.lease.cabinet.enums;


/**
 * <p>
 * 柜子ota升级状态
 * </p>
 *
 * @author zhousy
 * @since 2020-05-08
 */
public enum OtaUpgradeStatus {


    NOTSTART(0, "未升级"),
    FAIL(1, "升级失败"),
    SUCCESS(2, "升级成功"),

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

    OtaUpgradeStatus(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OtaUpgradeStatus get(Integer code) {
        for (OtaUpgradeStatus otaRuleStatus : values()) {
            if (otaRuleStatus.type.equals(code)) {
                return otaRuleStatus;
            }
        }
        return null;
    }

}
