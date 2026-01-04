package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 17:58
 * @Description: ${Description}
 */
public enum ChargingStatusAbnormalWarningValue {

    OUT_IN(0, "有输出有输入，电量长时间无变化!"),
    OUT_NOIN(1, "有输出无输入，电量长时间无变化!"),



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

    ChargingStatusAbnormalWarningValue(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static ChargingStatusAbnormalWarningValue get(Integer code) {
        for (ChargingStatusAbnormalWarningValue chargingStatusAbnormalWarningValue : values()) {
            if (chargingStatusAbnormalWarningValue.type.equals(code)) {
                return chargingStatusAbnormalWarningValue;
            }
        }
        return null;
    }
}
