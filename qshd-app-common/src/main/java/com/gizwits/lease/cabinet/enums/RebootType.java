package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-09 16:38
 * @Description: ${Description}
 */
public enum RebootType {

    REBOOT_QPP(1, "重启程序"),
    REBOOT_SYTEM(2, "重启系统"),
    REBOOT_POWER_OFF(3, "断电重启"),
    POWER_OFF(4, "断电"),
    REBOOT_NETWORK(5, "重启网络"),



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

    RebootType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static RebootType get(Integer code) {
        for (RebootType rebootType : values()) {
            if (rebootType.type.equals(code)) {
                return rebootType;
            }
        }
        return null;
    }
}
